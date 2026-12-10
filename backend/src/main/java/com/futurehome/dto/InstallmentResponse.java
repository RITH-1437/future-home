package com.futurehome.dto;

import com.futurehome.entity.Installment;

import java.math.BigDecimal;

public class InstallmentResponse {

    private Long id;
    private Long userId;
    private Long houseId;
    private Long customizationId;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private BigDecimal monthlyDue;
    private String expiryDate;
    private String status;
    private String createdAt;
    private String updatedAt;

    public static InstallmentResponse from(Installment installment) {
        InstallmentResponse response = new InstallmentResponse();
        response.id = installment.getId();
        response.userId = installment.getUserId();
        response.houseId = installment.getHouseId();
        response.customizationId = installment.getCustomizationId();
        response.totalAmount = installment.getTotalAmount();
        response.paidAmount = installment.getPaidAmount();
        response.remainingAmount = installment.getRemainingAmount();
        response.monthlyDue = installment.getMonthlyDue();
        response.expiryDate = installment.getExpiryDate() != null ? installment.getExpiryDate().toString() : null;
        response.status = installment.getStatus();
        response.createdAt = installment.getCreatedAt() != null ? installment.getCreatedAt().toString() : null;
        response.updatedAt = installment.getUpdatedAt() != null ? installment.getUpdatedAt().toString() : null;
        return response;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getHouseId() {
        return houseId;
    }

    public Long getCustomizationId() {
        return customizationId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public BigDecimal getRemainingAmount() {
        return remainingAmount;
    }

    public BigDecimal getMonthlyDue() {
        return monthlyDue;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
