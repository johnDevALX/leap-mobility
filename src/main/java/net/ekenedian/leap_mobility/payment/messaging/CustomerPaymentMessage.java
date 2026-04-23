package net.ekenedian.leap_mobility.payment.messaging;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CustomerPaymentMessage(
        BigDecimal amountPaid,
        String accountNumber,
        LocalDateTime transactionDate,
        String transactionReference
) {
}
