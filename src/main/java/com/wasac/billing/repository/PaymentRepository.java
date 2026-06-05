package com.wasac.billing.repository;

import com.wasac.billing.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByBillId(Long billId);
    List<Payment> findByBill_Customer_Id(Long customerId);
}
