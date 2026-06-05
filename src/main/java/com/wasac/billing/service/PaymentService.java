package com.wasac.billing.service;

import com.wasac.billing.common.exception.BadRequestException;
import com.wasac.billing.common.exception.ResourceNotFoundException;
import com.wasac.billing.domain.Bill;
import com.wasac.billing.domain.Payment;
import com.wasac.billing.domain.enums.BillStatus;
import com.wasac.billing.dto.payment.PaymentRequest;
import com.wasac.billing.dto.payment.PaymentResponse;
import com.wasac.billing.repository.BillRepository;
import com.wasac.billing.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BillRepository billRepository;

    @Transactional
    public PaymentResponse record(PaymentRequest request) {
        Bill bill = billRepository.findByBillReference(request.billReference())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Bill not found with reference: " + request.billReference()));

        if (bill.getStatus() == BillStatus.PAID) {
            throw new BadRequestException("Bill " + bill.getBillReference() + " is already fully paid");
        }
        if (bill.getStatus() == BillStatus.PENDING) {
            throw new BadRequestException("Bill must be approved before payments can be recorded");
        }

        BigDecimal amount = request.amountPaid();
        // Rule: support partial and full payments, but never exceed the balance.
        if (amount.compareTo(bill.getOutstandingBalance()) > 0) {
            throw new BadRequestException(
                    "Amount paid (" + amount + ") exceeds the outstanding balance ("
                            + bill.getOutstandingBalance() + ")");
        }

        // Rule: automatically update the outstanding balance.
        BigDecimal newPaid = bill.getAmountPaid().add(amount);
        BigDecimal newOutstanding = bill.getTotalAmount().subtract(newPaid);

        bill.setAmountPaid(newPaid);
        bill.setOutstandingBalance(newOutstanding);

        // Rule: mark bill as PAID when balance reaches zero, otherwise partial.
        if (newOutstanding.signum() <= 0) {
            bill.setOutstandingBalance(BigDecimal.ZERO);
            bill.setStatus(BillStatus.PAID);
        } else {
            bill.setStatus(BillStatus.PARTIALLY_PAID);
        }

        // Persisting the bill fires the AFTER UPDATE trigger; on PAID it notifies the customer.
        billRepository.save(bill);

        Payment payment = Payment.builder()
                .bill(bill)
                .amountPaid(amount)
                .paymentMethod(request.paymentMethod())
                .paymentDate(request.paymentDate() == null ? LocalDate.now() : request.paymentDate())
                .balanceAfter(bill.getOutstandingBalance())
                .build();

        return PaymentResponse.from(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> findByBill(Long billId) {
        return paymentRepository.findByBillId(billId).stream().map(PaymentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> findByCustomer(Long customerId) {
        return paymentRepository.findByBill_Customer_Id(customerId).stream().map(PaymentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> findAll() {
        return paymentRepository.findAll().stream().map(PaymentResponse::from).toList();
    }
}
