package com.wasac.billing.controller;

import com.wasac.billing.common.exception.BadRequestException;
import com.wasac.billing.dto.payment.PaymentRequest;
import com.wasac.billing.dto.payment.PaymentResponse;
import com.wasac.billing.security.UserPrincipal;
import com.wasac.billing.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "6. Payments", description = "Record customer payments (partial / full)")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
    @Operation(summary = "Record a payment against a bill (FINANCE/ADMIN)")
    public ResponseEntity<PaymentResponse> record(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.record(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
    @Operation(summary = "List all payments (FINANCE/ADMIN)")
    public List<PaymentResponse> findAll() {
        return paymentService.findAll();
    }

    @GetMapping("/bill/{billId}")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
    @Operation(summary = "List payments for a bill (FINANCE/ADMIN)")
    public List<PaymentResponse> findByBill(@PathVariable Long billId) {
        return paymentService.findByBill(billId);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
    @Operation(summary = "Payment history for a customer (FINANCE/ADMIN)")
    public List<PaymentResponse> findByCustomer(@PathVariable Long customerId) {
        return paymentService.findByCustomer(customerId);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "The authenticated customer's own payment history (CUSTOMER)")
    public List<PaymentResponse> myPayments(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal.getCustomerId() == null) {
            throw new BadRequestException("This user account is not linked to a customer profile");
        }
        return paymentService.findByCustomer(principal.getCustomerId());
    }
}
