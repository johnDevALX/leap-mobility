package net.ekenedian.leap_mobility.payment.repository;

import net.ekenedian.leap_mobility.payment.domain.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PaymentRecord p where p.transactionReference = :transactionReference")
    Optional<PaymentRecord> findByTransactionReferenceForUpdate(@Param("transactionReference") String transactionReference);
}
