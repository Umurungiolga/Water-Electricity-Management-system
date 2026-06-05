package com.wasac.billing.service;

import com.wasac.billing.common.exception.BadRequestException;
import com.wasac.billing.common.exception.ResourceNotFoundException;
import com.wasac.billing.domain.Customer;
import com.wasac.billing.domain.Meter;
import com.wasac.billing.domain.enums.Status;
import com.wasac.billing.dto.meter.MeterRequest;
import com.wasac.billing.dto.meter.MeterResponse;
import com.wasac.billing.repository.MeterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MeterService {

    private final MeterRepository meterRepository;
    private final CustomerService customerService;

    @Transactional
    public MeterResponse create(MeterRequest request) {
        if (meterRepository.existsByMeterNumber(request.meterNumber())) {
            throw new BadRequestException("Meter number " + request.meterNumber() + " already exists");
        }
        Customer customer = customerService.getEntity(request.customerId());
        LocalDate installationDate = request.installationDate() == null ? LocalDate.now() : request.installationDate();
        if (installationDate.isAfter(LocalDate.now())) {
            throw new BadRequestException("Installation date cannot be in the future");
        }
        Meter meter = Meter.builder()
                .meterNumber(request.meterNumber())
                .meterType(request.meterType())
                .installationDate(installationDate)
                .status(request.status() == null ? Status.ACTIVE : request.status())
                .customer(customer)
                .build();
        return MeterResponse.from(meterRepository.save(meter));
    }

    @Transactional(readOnly = true)
    public List<MeterResponse> findAll() {
        return meterRepository.findAll().stream().map(MeterResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MeterResponse> findByCustomer(Long customerId) {
        return meterRepository.findByCustomerId(customerId).stream().map(MeterResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Meter getEntity(Long id) {
        return meterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meter", id));
    }

    @Transactional(readOnly = true)
    public MeterResponse findById(Long id) {
        return MeterResponse.from(getEntity(id));
    }

    @Transactional
    public MeterResponse setStatus(Long id, Status status) {
        Meter meter = getEntity(id);
        meter.setStatus(status);
        return MeterResponse.from(meterRepository.save(meter));
    }
}
