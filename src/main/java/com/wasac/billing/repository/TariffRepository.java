package com.wasac.billing.repository;

import com.wasac.billing.domain.Tariff;
import com.wasac.billing.domain.enums.MeterType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TariffRepository extends JpaRepository<Tariff, Long> {

    Optional<Tariff> findByMeterTypeAndActiveTrue(MeterType meterType);

    List<Tariff> findByMeterTypeOrderByVersionDesc(MeterType meterType);

    Optional<Tariff> findFirstByMeterTypeOrderByVersionDesc(MeterType meterType);

    /**
     * Active tariff effective on/before the given billing cycle date.
     * Ensures new tariffs only apply to future billing cycles.
     */
    Optional<Tariff> findFirstByMeterTypeAndEffectiveFromLessThanEqualOrderByEffectiveFromDescVersionDesc(
            MeterType meterType, LocalDate date);
}
