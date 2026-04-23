package net.ekenedian.leap_mobility.payment.dto;

public record PaymentAcceptedResponse(
        String transactionReference,
        String status
) {
}
