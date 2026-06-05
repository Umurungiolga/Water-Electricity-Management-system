package com.wasac.billing.dto.payment;

import com.wasac.billing.domain.Payment;
import com.wasac.billing.domain.enums.BillStatus;
import com.wasac.billing.domain.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentResponse(
        Long id,
        String billReference,
        BigDecimal amountPaid,
        PaymentMethod paymentMethod,
        LocalDate paymentDate,
        BigDecimal balanceAfter,
        BillStatus billStatus
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(
                p.getId(), p.getBill().getBillReference(), p.getAmountPaid(),
                p.getPaymentMethod(), p.getPaymentDate(), p.getBalanceAfter(),
                p.getBill().getStatus());
    }
}
