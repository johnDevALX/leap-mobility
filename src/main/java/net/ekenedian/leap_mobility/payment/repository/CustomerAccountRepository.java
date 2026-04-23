package net.ekenedian.leap_mobility.payment.repository;

import net.ekenedian.leap_mobility.payment.domain.CustomerAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerAccountRepository extends JpaRepository<CustomerAccount, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CustomerAccount c where c.accountNumber = :accountNumber")
    Optional<CustomerAccount> findByAccountNumberForUpdate(@Param("accountNumber") String accountNumber);
}
