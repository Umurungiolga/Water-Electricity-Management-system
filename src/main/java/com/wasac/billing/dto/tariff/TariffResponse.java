package com.wasac.billing.dto.tariff;

import com.wasac.billing.domain.Tariff;
import com.wasac.billing.domain.enums.MeterType;
import com.wasac.billing.domain.enums.TariffType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TariffResponse(
        Long id,
        MeterType meterType,
        int version,
        TariffType tariffType,
        BigDecimal flatRatePerUnit,
        BigDecimal serviceCharge,
        BigDecimal vatPercentage,
        BigDecimal penaltyPercentage,
        LocalDate effectiveFrom,
        boolean active,
        List<Tier> tiers
) {
    public record Tier(BigDecimal fromUnit, BigDecimal toUnit, BigDecimal ratePerUnit) {
    }

    public static TariffResponse from(Tariff t) {
        List<Tier> tiers = t.getTiers().stream()
                .map(x -> new Tier(x.getFromUnit(), x.getToUnit(), x.getRatePerUnit()))
                .toList();
        return new TariffResponse(
                t.getId(), t.getMeterType(), t.getVersion(), t.getTariffType(),
                t.getFlatRatePerUnit(), t.getServiceCharge(), t.getVatPercentage(),
                t.getPenaltyPercentage(), t.getEffectiveFrom(), t.isActive(), tiers);
    }
}
