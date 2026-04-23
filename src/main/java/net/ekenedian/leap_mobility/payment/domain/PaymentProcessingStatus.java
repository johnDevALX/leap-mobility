package net.ekenedian.leap_mobility.payment.domain;

import lombok.Getter;

@Getter
public enum PaymentProcessingStatus {
    PROCESSING(false),
    APPLIED(true),
    FAILED(true);

    private final boolean finalState;

    PaymentProcessingStatus(boolean finalState) {
        this.finalState = finalState;
    }

}
