package com.futurehome.controller;

import com.futurehome.dto.ApiResponse;
import com.futurehome.dto.CreateInstallmentRequest;
import com.futurehome.dto.InstallmentPaymentResponse;
import com.futurehome.dto.InstallmentResponse;
import com.futurehome.dto.MakePaymentRequest;
import com.futurehome.entity.Installment;
import com.futurehome.entity.InstallmentPayment;
import com.futurehome.entity.User;
import com.futurehome.service.InstallmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/installments")
public class InstallmentController {

    private final InstallmentService installmentService;

    public InstallmentController(InstallmentService installmentService) {
        this.installmentService = installmentService;
    }

    @PostMapping
    public ResponseEntity<?> create(
            @Valid @RequestBody CreateInstallmentRequest request,
            @AuthenticationPrincipal User user) {
        try {
            Installment installment = installmentService.create(user.getId(), request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, InstallmentResponse.from(installment), "Installment plan created"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, null, e.getMessage()));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> myInstallments(@AuthenticationPrincipal User user) {
        List<InstallmentResponse> installments = installmentService.listForUser(user.getId())
                .stream()
                .map(InstallmentResponse::from)
                .toList();

        return ResponseEntity.ok(new ApiResponse<>(true, installments, null));
    }

    @GetMapping("/{installmentId}/payments")
    public ResponseEntity<?> paymentHistory(
            @PathVariable Long installmentId,
            @AuthenticationPrincipal User user) {
        if (installmentService.findForUser(installmentId, user.getId()).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, null, "Installment plan not found"));
        }

        List<InstallmentPaymentResponse> payments = installmentService.listPayments(installmentId)
                .stream()
                .map(InstallmentPaymentResponse::from)
                .toList();

        return ResponseEntity.ok(new ApiResponse<>(true, payments, null));
    }

    @PostMapping("/{installmentId}/payments")
    public ResponseEntity<?> pay(
            @PathVariable Long installmentId,
            @Valid @RequestBody MakePaymentRequest request,
            @AuthenticationPrincipal User user) {
        Installment installment = installmentService.findForUser(installmentId, user.getId()).orElse(null);

        if (installment == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, null, "Installment plan not found"));
        }

        try {
            InstallmentPayment payment = installmentService.recordPayment(installment, user.getId(), request);
            Installment refreshed = installmentService.findForUser(installmentId, user.getId()).orElse(installment);

            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, new PaymentResult(
                    InstallmentResponse.from(refreshed),
                    InstallmentPaymentResponse.from(payment)
            ), "Payment recorded"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, null, e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse<>(false, null, e.getMessage()));
        }
    }

    public record PaymentResult(InstallmentResponse installment, InstallmentPaymentResponse payment) {
    }
}
