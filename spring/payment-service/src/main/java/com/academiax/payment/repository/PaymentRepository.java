package com.academiax.payment.repository;

import com.academiax.payment.entity.Payment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {
    Optional<Payment> findByEnrollmentId(String enrollmentId);
    List<Payment> findByStudentId(String studentId);
}
