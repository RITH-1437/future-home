package com.futurehome.dto;

import com.futurehome.entity.InstallmentPayment;

import java.math.BigDecimal;

public class InstallmentPaymentResponse {

    private Long id;
    private Long installmentId;
    private BigDecimal amount;
    private String method;
    private String status;
    private String createdAt;

    public static InstallmentPaymentResponse from(InstallmentPayment payment) {
        InstallmentPaymentResponse response = new InstallmentPaymentResponse();
        response.id = payment.getId();
        response.installmentId = payment.getInstallmentId();
        response.amount = payment.getAmount();
        response.method = payment.getMethod();
        response.status = payment.getStatus();
        response.createdAt = payment.getCreatedAt() != null ? payment.getCreatedAt().toString() : null;
        return response;
    }

    public Long getId() {
        return id;
    }

    public Long getInstallmentId() {
        return installmentId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getMethod() {
        return method;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
