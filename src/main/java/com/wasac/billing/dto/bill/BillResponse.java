package com.wasac.billing.dto.bill;

import com.wasac.billing.domain.Bill;
import com.wasac.billing.domain.enums.BillStatus;
import com.wasac.billing.domain.enums.BillType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BillResponse(
        Long id,
        String billReference,
        Long customerId,
        String customerName,
        int billingMonth,
        int billingYear,
        BigDecimal consumption,
        BigDecimal consumptionCharge,
        BigDecimal serviceCharge,
        BigDecimal vatAmount,
        BigDecimal penaltyAmount,
        BigDecimal totalAmount,
        BigDecimal amountPaid,
        BigDecimal outstandingBalance,
        BillStatus status,
        BillType billType,
        LocalDate generatedDate,
        LocalDate dueDate
) {
    public static BillResponse from(Bill b) {
        return new BillResponse(
                b.getId(), b.getBillReference(), b.getCustomer().getId(), b.getCustomer().getFullName(),
                b.getBillingMonth(), b.getBillingYear(), b.getConsumption(), b.getConsumptionCharge(),
                b.getServiceCharge(), b.getVatAmount(), b.getPenaltyAmount(), b.getTotalAmount(),
                b.getAmountPaid(), b.getOutstandingBalance(), b.getStatus(), b.getBillType(),
                b.getGeneratedDate(), b.getDueDate());
    }
}
