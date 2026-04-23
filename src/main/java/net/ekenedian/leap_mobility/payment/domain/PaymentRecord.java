package net.ekenedian.leap_mobility.payment.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.ekenedian.leap_mobility.payment.messaging.CustomerPaymentMessage;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "payment_records",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_payment_records_transaction_reference", columnNames = "transaction_reference")
        },
        indexes = {
                @Index(name = "idx_payment_records_status", columnList = "status")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_reference", nullable = false, updatable = false, length = 55)
    private String transactionReference;

    @Column(name = "account_number", nullable = false, length = 10)
    private String accountNumber;

    @Column(name = "amount_paid", nullable = false, precision = 19, scale = 2)
    private BigDecimal amountPaid;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentProcessingStatus status;

    @Column(name = "failure_reason", length = 255)
    private String failureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private Instant updatedAt;

    public static PaymentRecord processing(CustomerPaymentMessage message) {
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.transactionReference = message.transactionReference();
        paymentRecord.accountNumber = message.accountNumber();
        paymentRecord.amountPaid = message.amountPaid();
        paymentRecord.transactionDate = message.transactionDate();
        paymentRecord.status = PaymentProcessingStatus.PROCESSING;
        return paymentRecord;
    }

    public void refreshFrom(CustomerPaymentMessage message) {
        this.accountNumber = message.accountNumber();
        this.amountPaid = message.amountPaid();
        this.transactionDate = message.transactionDate();
        this.status = PaymentProcessingStatus.PROCESSING;
        this.failureReason = null;
    }

    public void markApplied() {
        this.status = PaymentProcessingStatus.APPLIED;
        this.failureReason = null;
    }

    public void markFailed(String reason) {
        this.status = PaymentProcessingStatus.FAILED;
        this.failureReason = reason;
    }

    public boolean isFinalState() {
        return status.isFinalState();
    }


}
