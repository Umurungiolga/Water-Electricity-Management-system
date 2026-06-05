package com.wasac.billing.controller;

import com.wasac.billing.common.exception.BadRequestException;
import com.wasac.billing.dto.bill.BillResponse;
import com.wasac.billing.dto.bill.GenerateBillRequest;
import com.wasac.billing.security.UserPrincipal;
import com.wasac.billing.service.BillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "5. Bills", description = "Postpaid bill generation, approval and retrieval")
public class BillController {

    private final BillService billService;

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
    @Operation(summary = "Generate a postpaid bill from a meter reading (FINANCE/ADMIN)")
    public ResponseEntity<BillResponse> generate(@Valid @RequestBody GenerateBillRequest request) {
        return ResponseEntity.ok(billService.generate(request));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('FINANCE','ADMIN')")
    @Operation(summary = "Approve a pending bill (FINANCE/ADMIN)")
    public BillResponse approve(@PathVariable Long id) {
        return billService.approve(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE','OPERATOR')")
    @Operation(summary = "List all bills (staff)")
    public List<BillResponse> findAll() {
        return billService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE','OPERATOR')")
    @Operation(summary = "Get a bill by id (staff)")
    public BillResponse findById(@PathVariable Long id) {
        return billService.findById(id);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE','OPERATOR')")
    @Operation(summary = "List bills for a customer (staff)")
    public List<BillResponse> findByCustomer(@PathVariable Long customerId) {
        return billService.findByCustomer(customerId);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "List the authenticated customer's own bills (CUSTOMER)")
    public List<BillResponse> myBills(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal.getCustomerId() == null) {
            throw new BadRequestException("This user account is not linked to a customer profile");
        }
        return billService.findByCustomer(principal.getCustomerId());
    }

    @PostMapping("/apply-penalties")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "Run the sp_apply_late_penalties stored procedure (cursor) on overdue bills (ADMIN/FINANCE)")
    public String applyPenalties(@RequestParam(defaultValue = "5") BigDecimal rate) {
        return billService.applyLatePenalties(rate);
    }
}
