package com.futurehome.repository;

import com.futurehome.entity.Installment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InstallmentRepository extends JpaRepository<Installment, Long> {

    List<Installment> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Installment> findByIdAndUserId(Long id, Long userId);
}
