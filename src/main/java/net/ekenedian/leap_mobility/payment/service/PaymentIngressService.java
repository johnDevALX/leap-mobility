package net.ekenedian.leap_mobility.payment.service;

import lombok.RequiredArgsConstructor;
import net.ekenedian.leap_mobility.payment.dto.CustomerPaymentRequest;
import net.ekenedian.leap_mobility.payment.messaging.CustomerPaymentMessage;
import net.ekenedian.leap_mobility.payment.messaging.PaymentProducer;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentIngressService {

    private final PaymentProducer paymentProducer;

    public String enqueue(CustomerPaymentRequest request) {
        validate(request);

        CustomerPaymentMessage message = new CustomerPaymentMessage(
                request.transactionAmount(),
                request.customerId(),
                request.transactionDate(),
                request.transactionReference()
        );

        paymentProducer.publish(message);
        return message.transactionReference();
    }

    private void validate(CustomerPaymentRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }

        if (request.transactionAmount() == null || request.transactionAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("transactionAmount must be greater than 0");
        }

        if (request.customerId() == null) {
            throw new IllegalArgumentException("customerId is required");
        }

        if (request.transactionDate() == null) {
            throw new IllegalArgumentException("transactionDate is required");
        }

        if (isBlank(request.transactionReference())) {
            throw new IllegalArgumentException("transactionReference is required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
