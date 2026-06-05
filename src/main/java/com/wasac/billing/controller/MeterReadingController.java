package com.wasac.billing.controller;

import com.wasac.billing.dto.reading.MeterReadingRequest;
import com.wasac.billing.dto.reading.MeterReadingResponse;
import com.wasac.billing.service.MeterReadingService;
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
@RequestMapping("/api/readings")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "3. Meter Readings", description = "Capture and review monthly meter readings")
public class MeterReadingController {

    private final MeterReadingService readingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('OPERATOR','ADMIN')")
    @Operation(summary = "Capture a meter reading (OPERATOR/ADMIN)")
    public ResponseEntity<MeterReadingResponse> capture(@Valid @RequestBody MeterReadingRequest request) {
        return ResponseEntity.ok(readingService.capture(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE')")
    @Operation(summary = "List all readings")
    public List<MeterReadingResponse> findAll() {
        return readingService.findAll();
    }

    @GetMapping("/meter/{meterId}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE')")
    @Operation(summary = "List readings for a meter")
    public List<MeterReadingResponse> findByMeter(@PathVariable Long meterId) {
        return readingService.findByMeter(meterId);
    }
}
