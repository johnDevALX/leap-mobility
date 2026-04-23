package net.ekenedian.leap_mobility.payment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
        name = "customer_accounts",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_customer_accounts_account_number", columnNames = "account_number")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, updatable = false, length = 64)
    private String accountNumber;

    @Column(name = "outstanding_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal outstandingBalance;

    @Version
    @Column(name = "entity_version", nullable = false)
    private Long entityVersion;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private Instant updatedAt;

    public CustomerAccount(String accountNumber, BigDecimal outstandingBalance) {
        this.accountNumber = accountNumber;
        this.outstandingBalance = outstandingBalance;
    }

    public void applyPayment(BigDecimal amountPaid) {
        if (amountPaid == null || amountPaid.signum() <= 0) {
            return;
        }

        BigDecimal newOutstandingBalance = outstandingBalance.subtract(amountPaid);
        this.outstandingBalance = newOutstandingBalance.signum() < 0 ? BigDecimal.ZERO : newOutstandingBalance;
    }

}
