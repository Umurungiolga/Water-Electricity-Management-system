package com.wasac.billing.service;

import com.wasac.billing.common.exception.BadRequestException;
import com.wasac.billing.common.exception.ResourceNotFoundException;
import com.wasac.billing.domain.Tariff;
import com.wasac.billing.domain.TariffTier;
import com.wasac.billing.domain.enums.MeterType;
import com.wasac.billing.domain.enums.TariffType;
import com.wasac.billing.dto.tariff.TariffRequest;
import com.wasac.billing.dto.tariff.TariffResponse;
import com.wasac.billing.repository.TariffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TariffService {

    private final TariffRepository tariffRepository;

    @Transactional
    public TariffResponse create(TariffRequest request) {
        validate(request);

        LocalDate today = LocalDate.now();
        // Rule: new tariffs apply only to future billing cycles.
        LocalDate nextBillingCycle = today.withDayOfMonth(1).plusMonths(1);
        LocalDate effectiveFrom = request.effectiveFrom() != null
                ? request.effectiveFrom()
                : nextBillingCycle;
        if (effectiveFrom.isBefore(nextBillingCycle)) {
            throw new BadRequestException("effectiveFrom must be on or after the first day of the next billing cycle");
        }

        // Rule: tariffs are versioned. Increment version per meter type.
        int nextVersion = tariffRepository.findFirstByMeterTypeOrderByVersionDesc(request.meterType())
                .map(t -> t.getVersion() + 1)
                .orElse(1);

        // Deactivate the current active tariff for this meter type.
        tariffRepository.findByMeterTypeAndActiveTrue(request.meterType())
                .ifPresent(active -> {
                    active.setActive(false);
                    tariffRepository.save(active);
                });

        Tariff tariff = Tariff.builder()
                .meterType(request.meterType())
                .version(nextVersion)
                .tariffType(request.tariffType())
                .flatRatePerUnit(request.flatRatePerUnit())
                .serviceCharge(nz(request.serviceCharge()))
                .vatPercentage(nz(request.vatPercentage()))
                .penaltyPercentage(nz(request.penaltyPercentage()))
                .effectiveFrom(effectiveFrom)
                .active(true)
                .build();

        if (request.tariffType() == TariffType.TIERED && request.tiers() != null) {
            for (var tr : request.tiers()) {
                TariffTier tier = TariffTier.builder()
                        .tariff(tariff)
                        .fromUnit(tr.fromUnit())
                        .toUnit(tr.toUnit())
                        .ratePerUnit(tr.ratePerUnit())
                        .build();
                tariff.getTiers().add(tier);
            }
        }

        return TariffResponse.from(tariffRepository.save(tariff));
    }

    private void validate(TariffRequest request) {
        if (request.tariffType() == TariffType.FLAT) {
            if (request.flatRatePerUnit() == null || request.flatRatePerUnit().signum() < 0) {
                throw new BadRequestException("flatRatePerUnit is required (>= 0) for a FLAT tariff");
            }
        } else { // TIERED
            if (request.tiers() == null || request.tiers().isEmpty()) {
                throw new BadRequestException("At least one tier is required for a TIERED tariff");
            }
        }
    }

    private BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    @Transactional(readOnly = true)
    public List<TariffResponse> findAll() {
        return tariffRepository.findAll().stream().map(TariffResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TariffResponse> findHistory(MeterType meterType) {
        return tariffRepository.findByMeterTypeOrderByVersionDesc(meterType)
                .stream().map(TariffResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TariffResponse findById(Long id) {
        return TariffResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public Tariff getEntity(Long id) {
        return tariffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tariff", id));
    }

    /**
     * Resolve the tariff applicable to a billing cycle: the latest version whose
     * effectiveFrom is on or before the billing cycle start date.
     */
    @Transactional(readOnly = true)
    public Tariff resolveForBilling(MeterType meterType, LocalDate billingCycleDate) {
        return tariffRepository
                .findFirstByMeterTypeAndEffectiveFromLessThanEqualOrderByEffectiveFromDescVersionDesc(
                        meterType, billingCycleDate)
                .orElseThrow(() -> new BadRequestException(
                        "No tariff configured for " + meterType + " effective on or before " + billingCycleDate));
    }
}
