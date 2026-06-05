package com.wasac.billing.service;

import com.wasac.billing.common.exception.BadRequestException;
import com.wasac.billing.common.exception.ResourceNotFoundException;
import com.wasac.billing.domain.Meter;
import com.wasac.billing.domain.MeterReading;
import com.wasac.billing.domain.enums.Status;
import com.wasac.billing.dto.reading.MeterReadingRequest;
import com.wasac.billing.dto.reading.MeterReadingResponse;
import com.wasac.billing.repository.MeterReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MeterReadingService {

    private final MeterReadingRepository readingRepository;
    private final MeterService meterService;

    @Transactional
    public MeterReadingResponse capture(MeterReadingRequest request) {
        Meter meter = meterService.getEntity(request.meterId());

        // Rule: meter must be active.
        if (meter.getStatus() != Status.ACTIVE) {
            throw new BadRequestException("Cannot capture a reading for an inactive meter");
        }

        LocalDate readingDate = request.readingDate() == null ? LocalDate.now() : request.readingDate();
        int month = readingDate.getMonthValue();
        int year = readingDate.getYear();

        // Rule: only one reading per meter per Month/Year.
        if (readingRepository.existsByMeterIdAndBillingYearAndBillingMonth(meter.getId(), year, month)) {
            throw new BadRequestException(
                    "A reading already exists for meter " + meter.getMeterNumber()
                            + " for " + month + "/" + year);
        }

        // Resolve previous reading: explicit value, else last current reading, else 0.
        BigDecimal previous = request.previousReading();
        if (previous == null) {
            previous = readingRepository
                    .findFirstByMeterIdOrderByBillingYearDescBillingMonthDesc(meter.getId())
                    .map(MeterReading::getCurrentReading)
                    .orElse(BigDecimal.ZERO);
        }

        // Rule: current reading must be greater than previous reading.
        if (request.currentReading().compareTo(previous) <= 0) {
            throw new BadRequestException(
                    "Current reading (" + request.currentReading()
                            + ") must be greater than previous reading (" + previous + ")");
        }

        BigDecimal consumption = request.currentReading().subtract(previous);

        MeterReading reading = MeterReading.builder()
                .meter(meter)
                .previousReading(previous)
                .currentReading(request.currentReading())
                .consumption(consumption)
                .readingDate(readingDate)
                .billingMonth(month)
                .billingYear(year)
                .billed(false)
                .build();

        return MeterReadingResponse.from(readingRepository.save(reading));
    }

    @Transactional(readOnly = true)
    public List<MeterReadingResponse> findAll() {
        return readingRepository.findAll().stream().map(MeterReadingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MeterReadingResponse> findByMeter(Long meterId) {
        return readingRepository.findByMeterId(meterId).stream().map(MeterReadingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public MeterReading getEntity(Long id) {
        return readingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MeterReading", id));
    }
}
