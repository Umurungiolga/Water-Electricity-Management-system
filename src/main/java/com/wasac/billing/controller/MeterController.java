package com.wasac.billing.controller;

import com.wasac.billing.domain.enums.Status;
import com.wasac.billing.dto.meter.MeterRequest;
import com.wasac.billing.dto.meter.MeterResponse;
import com.wasac.billing.service.MeterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meters")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "2. Meters", description = "Meter installation and management")
public class MeterController {

    private final MeterService meterService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Register a new meter for a customer (ADMIN)")
    public ResponseEntity<MeterResponse> create(@Valid @RequestBody MeterRequest request) {
        return ResponseEntity.ok(meterService.create(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE')")
    @Operation(summary = "List all meters")
    public List<MeterResponse> findAll() {
        return meterService.findAll();
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE')")
    @Operation(summary = "List meters for a customer")
    public List<MeterResponse> findByCustomer(@PathVariable Long customerId) {
        return meterService.findByCustomer(customerId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE')")
    @Operation(summary = "Get a meter by id")
    public MeterResponse findById(@PathVariable Long id) {
        return meterService.findById(id);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate / deactivate a meter (ADMIN)")
    public MeterResponse setStatus(@PathVariable Long id, @RequestParam Status status) {
        return meterService.setStatus(id, status);
    }
}
