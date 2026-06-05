package com.wasac.billing.service;

import com.wasac.billing.common.exception.BadRequestException;
import com.wasac.billing.common.exception.ResourceNotFoundException;
import com.wasac.billing.domain.*;
import com.wasac.billing.domain.enums.BillStatus;
import com.wasac.billing.domain.enums.BillType;
import com.wasac.billing.domain.enums.Status;
import com.wasac.billing.domain.enums.TariffType;
import com.wasac.billing.dto.bill.BillResponse;
import com.wasac.billing.dto.bill.GenerateBillRequest;
import com.wasac.billing.repository.BillRepository;
import com.wasac.billing.repository.MeterReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BillService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final BillRepository billRepository;
    private final MeterReadingRepository readingRepository;
    private final MeterReadingService readingService;
    private final TariffService tariffService;
    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public BillResponse generate(GenerateBillRequest request) {
        MeterReading reading = readingService.getEntity(request.readingId());

        if (reading.isBilled() || billRepository.existsByMeterReadingId(reading.getId())) {
            throw new BadRequestException("This reading has already been billed");
        }

        Meter meter = reading.getMeter();
        Customer customer = meter.getCustomer();

        // Rule: inactive customers cannot receive bills.
        if (customer.getStatus() != Status.ACTIVE) {
            throw new BadRequestException("Cannot generate a bill for an inactive customer");
        }

        LocalDate cycleDate = LocalDate.of(reading.getBillingYear(), reading.getBillingMonth(), 1);
        Tariff tariff = tariffService.resolveForBilling(meter.getMeterType(), cycleDate);

        BigDecimal consumption = reading.getConsumption();
        BigDecimal consumptionCharge = computeConsumptionCharge(tariff, consumption);
        BigDecimal serviceCharge = scale(tariff.getServiceCharge());
        BigDecimal subtotal = consumptionCharge.add(serviceCharge);
        BigDecimal vat = scale(subtotal.multiply(tariff.getVatPercentage()).divide(HUNDRED, 4, RoundingMode.HALF_UP));
        BigDecimal total = subtotal.add(vat);

        LocalDate generatedDate = LocalDate.now();
        LocalDate dueDate = request.dueDate() != null ? request.dueDate() : generatedDate.plusDays(15);

        Bill bill = Bill.builder()
                .billReference(buildReference(reading))
                .customer(customer)
                .meterReading(reading)
                .tariff(tariff)
                .billingMonth(reading.getBillingMonth())
                .billingYear(reading.getBillingYear())
                .consumption(consumption)
                .consumptionCharge(consumptionCharge)
                .serviceCharge(serviceCharge)
                .vatAmount(vat)
                .penaltyAmount(BigDecimal.ZERO)
                .totalAmount(total)
                .amountPaid(BigDecimal.ZERO)
                .outstandingBalance(total)
                .status(BillStatus.PENDING)
                .billType(BillType.POSTPAID)
                .generatedDate(generatedDate)
                .dueDate(dueDate)
                .build();

        reading.setBilled(true);
        readingRepository.save(reading);

        // On insert, a database trigger creates the "bill processed" notification.
        Bill saved = billRepository.save(bill);
        return BillResponse.from(saved);
    }

    private BigDecimal computeConsumptionCharge(Tariff tariff, BigDecimal consumption) {
        if (tariff.getTariffType() == TariffType.FLAT) {
            BigDecimal rate = tariff.getFlatRatePerUnit() == null ? BigDecimal.ZERO : tariff.getFlatRatePerUnit();
            return scale(consumption.multiply(rate));
        }
        // TIERED: charge each consumption band at its own rate.
        BigDecimal charge = BigDecimal.ZERO;
        for (TariffTier tier : tariff.getTiers()) {
            BigDecimal upper = tier.getToUnit() != null ? tier.getToUnit() : consumption;
            BigDecimal unitsInTier = consumption.min(upper).subtract(tier.getFromUnit());
            if (unitsInTier.signum() > 0) {
                charge = charge.add(unitsInTier.multiply(tier.getRatePerUnit()));
            }
        }
        return scale(charge);
    }

    private String buildReference(MeterReading reading) {
        return String.format("WB-%d%02d-%s",
                reading.getBillingYear(), reading.getBillingMonth(), reading.getMeter().getMeterNumber());
    }

    private BigDecimal scale(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public BillResponse approve(Long id) {
        Bill bill = getEntity(id);
        if (bill.getStatus() != BillStatus.PENDING) {
            throw new BadRequestException("Only PENDING bills can be approved");
        }
        bill.setStatus(BillStatus.APPROVED);
        return BillResponse.from(billRepository.save(bill));
    }

    @Transactional(readOnly = true)
    public List<BillResponse> findAll() {
        return billRepository.findAll().stream().map(BillResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BillResponse> findByCustomer(Long customerId) {
        return billRepository.findByCustomerId(customerId).stream().map(BillResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BillResponse findById(Long id) {
        return BillResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public Bill getEntity(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill", id));
    }

    /**
     * Invokes the database stored procedure {@code sp_apply_late_penalties}
     * (which uses an explicit cursor) to add penalties to all overdue bills.
     */
    @Transactional
    public String applyLatePenalties(BigDecimal penaltyRate) {
        if (penaltyRate == null || penaltyRate.signum() < 0) {
            throw new BadRequestException("penaltyRate must be >= 0");
        }
        jdbcTemplate.update("CALL sp_apply_late_penalties(?)", penaltyRate);
        return "Late penalties applied to overdue bills at " + penaltyRate + "% via sp_apply_late_penalties.";
    }
}
