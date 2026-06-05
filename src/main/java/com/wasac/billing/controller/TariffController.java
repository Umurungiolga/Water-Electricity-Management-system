package com.wasac.billing.controller;

import com.wasac.billing.domain.enums.MeterType;
import com.wasac.billing.dto.tariff.TariffRequest;
import com.wasac.billing.dto.tariff.TariffResponse;
import com.wasac.billing.service.TariffService;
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
@RequestMapping("/api/tariffs")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "4. Tariffs & Taxes", description = "Versioned tariff, service charge, VAT and penalty configuration")
public class TariffController {

    private final TariffService tariffService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Configure a new tariff version (ADMIN)")
    public ResponseEntity<TariffResponse> create(@Valid @RequestBody TariffRequest request) {
        return ResponseEntity.ok(tariffService.create(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "List all tariffs")
    public List<TariffResponse> findAll() {
        return tariffService.findAll();
    }

    @GetMapping("/history/{meterType}")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "Tariff version history for a meter type")
    public List<TariffResponse> history(@PathVariable MeterType meterType) {
        return tariffService.findHistory(meterType);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "Get a tariff by id")
    public TariffResponse findById(@PathVariable Long id) {
        return tariffService.findById(id);
    }
}
