package com.futurehome.repository;

import com.futurehome.entity.InstallmentPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InstallmentPaymentRepository extends JpaRepository<InstallmentPayment, Long> {

    List<InstallmentPayment> findByInstallmentIdOrderByCreatedAtDesc(Long installmentId);
}
