package net.ekenedian.leap_mobility.payment.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerPaymentRequest(
        @JsonProperty("transaction_amount")
        @DecimalMin(value = "1")
        @NotNull
        BigDecimal transactionAmount,

        @JsonProperty("customer_id")
        @NotNull
        String customerId,

        @JsonProperty("transaction_date")
        @NotNull
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime transactionDate,

        @JsonProperty("transaction_reference")
        @NotNull
        String transactionReference
) {

}
