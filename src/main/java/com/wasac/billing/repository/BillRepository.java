package com.wasac.billing.repository;

import com.wasac.billing.domain.Bill;
import com.wasac.billing.domain.enums.BillStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {

    Optional<Bill> findByBillReference(String billReference);

    List<Bill> findByCustomerId(Long customerId);

    List<Bill> findByStatus(BillStatus status);

    boolean existsByMeterReadingId(Long meterReadingId);

    boolean existsByCustomerIdAndBillingYearAndBillingMonth(Long customerId, int billingYear, int billingMonth);
}
