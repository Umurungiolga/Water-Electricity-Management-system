package com.wasac.billing.repository;

import com.wasac.billing.domain.MeterReading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {

    boolean existsByMeterIdAndBillingYearAndBillingMonth(Long meterId, int billingYear, int billingMonth);

    Optional<MeterReading> findFirstByMeterIdOrderByBillingYearDescBillingMonthDesc(Long meterId);

    List<MeterReading> findByMeterId(Long meterId);
}
