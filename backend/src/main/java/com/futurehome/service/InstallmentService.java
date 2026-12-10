package com.futurehome.service;

import com.futurehome.dto.CreateInstallmentRequest;
import com.futurehome.dto.MakePaymentRequest;
import com.futurehome.entity.Installment;
import com.futurehome.entity.InstallmentPayment;
import com.futurehome.repository.InstallmentPaymentRepository;
import com.futurehome.repository.InstallmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class InstallmentService {

    private static final BigDecimal MONTHLY_RATE = new BigDecimal("0.02");
    private static final int MAX_MONTHS = 24;

    private final InstallmentRepository installmentRepository;
    private final InstallmentPaymentRepository paymentRepository;

    public InstallmentService(
            InstallmentRepository installmentRepository,
            InstallmentPaymentRepository paymentRepository) {
        this.installmentRepository = installmentRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public Installment create(Long userId, CreateInstallmentRequest request) {
        if (request.getDownPayment().compareTo(request.getTotalAmount()) > 0) {
            throw new IllegalArgumentException("Down payment cannot exceed the total amount.");
        }

        BigDecimal remaining = request.getTotalAmount().subtract(request.getDownPayment());

        Installment installment = new Installment();
        installment.setUserId(userId);
        installment.setHouseId(request.getHouseId());
        installment.setCustomizationId(request.getCustomizationId());
        installment.setTotalAmount(request.getTotalAmount());
        installment.setPaidAmount(request.getDownPayment());
        installment.setRemainingAmount(remaining);
        installment.setMonthlyDue(remaining.multiply(MONTHLY_RATE).setScale(2, RoundingMode.HALF_UP));
        installment.setExpiryDate(LocalDate.now().plusMonths(MAX_MONTHS));
        installment.setStatus(remaining.signum() == 0 ? "completed" : "pending");

        return installmentRepository.save(installment);
    }

    public List<Installment> listForUser(Long userId) {
        return installmentRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Optional<Installment> findForUser(Long installmentId, Long userId) {
        return installmentRepository.findByIdAndUserId(installmentId, userId);
    }

    public List<InstallmentPayment> listPayments(Long installmentId) {
        return paymentRepository.findByInstallmentIdOrderByCreatedAtDesc(installmentId);
    }

    @Transactional
    public InstallmentPayment recordPayment(Installment installment, Long userId, MakePaymentRequest request) {
        if ("cancelled".equals(installment.getStatus())) {
            throw new IllegalStateException("This installment plan is cancelled.");
        }

        if ("completed".equals(installment.getStatus()) || installment.getRemainingAmount().signum() == 0) {
            throw new IllegalStateException("This installment plan is already fully paid.");
        }

        if (request.getAmount().compareTo(installment.getRemainingAmount()) > 0) {
            throw new IllegalArgumentException("Payment exceeds the remaining balance.");
        }

        InstallmentPayment payment = new InstallmentPayment();
        payment.setInstallmentId(installment.getId());
        payment.setUserId(userId);
        payment.setAmount(request.getAmount());
        payment.setMethod(request.getMethod() == null ? "credit_card" : request.getMethod());
        payment.setStatus("success");

        InstallmentPayment saved = paymentRepository.save(payment);

        BigDecimal paid = installment.getPaidAmount().add(request.getAmount());
        BigDecimal remaining = installment.getRemainingAmount().subtract(request.getAmount());
        installment.setPaidAmount(paid);
        installment.setRemainingAmount(remaining);
        installment.setStatus(remaining.signum() == 0 ? "completed" : "active");
        installmentRepository.save(installment);

        return saved;
    }
}
