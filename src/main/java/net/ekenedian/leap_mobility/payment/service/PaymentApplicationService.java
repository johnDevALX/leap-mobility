package net.ekenedian.leap_mobility.payment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.ekenedian.leap_mobility.payment.domain.CustomerAccount;
import net.ekenedian.leap_mobility.payment.domain.PaymentRecord;
import net.ekenedian.leap_mobility.payment.messaging.CustomerPaymentMessage;
import net.ekenedian.leap_mobility.payment.repository.CustomerAccountRepository;
import net.ekenedian.leap_mobility.payment.repository.PaymentRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentApplicationService {
    private final PaymentRecordRepository paymentRecordRepository;
    private final CustomerAccountRepository customerAccountRepository;


    @Transactional
    public void apply(CustomerPaymentMessage message) {
        PaymentRecord paymentRecord = paymentRecordRepository
                .findByTransactionReferenceForUpdate(message.transactionReference())
                .orElse(null);

        if (paymentRecord != null && paymentRecord.isFinalState()) {
            log.warn("Skipping message with final-state transaction reference. payload=[{}]", message);
            return;
        }

        if (paymentRecord == null) {
            paymentRecord = paymentRecordRepository.save(PaymentRecord.processing(message));
        } else {
            paymentRecord.refreshFrom(message);
        }

        Optional<CustomerAccount> accountOptional = customerAccountRepository
                .findByAccountNumberForUpdate(message.accountNumber());

        if (accountOptional.isEmpty()) {
            paymentRecord.markFailed("ACCOUNT_NOT_FOUND");
            log.warn("Account not found for payment message. payload=[{}]", message);
            return;
        }

        CustomerAccount customerAccount = accountOptional.get();
        customerAccount.applyPayment(message.amountPaid());
        paymentRecord.markApplied();

        log.info(
                "Payment applied. reference=[{}], account=[{}], outstanding_balance=[{}]",
                message.transactionReference(),
                message.accountNumber(),
                customerAccount.getOutstandingBalance()
        );
    }
}
