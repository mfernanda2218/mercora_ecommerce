package com.mercora.ecommerce.payments.service;

import com.mercora.ecommerce.payments.entity.Payment;
import com.mercora.ecommerce.payments.entity.PaymentMethod;
import com.mercora.ecommerce.payments.entity.PaymentStatus;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    public Payment simulatePayment(Payment payment, String cardNumber) {
        PaymentStatus status;

        if (payment.getMethod() == PaymentMethod.CREDIT_CARD && isCardDeclined(cardNumber)) {
            status = PaymentStatus.DECLINED;
        } else {
            status = PaymentStatus.APPROVED;
        }

        payment.setStatus(status);
        payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        return payment;
    }

    private boolean isCardDeclined(String cardNumber) {
        return cardNumber != null && cardNumber.endsWith("0000");
    }
}
