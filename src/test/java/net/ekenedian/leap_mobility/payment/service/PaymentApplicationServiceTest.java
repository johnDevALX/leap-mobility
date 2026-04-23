package net.ekenedian.leap_mobility.payment.service;

import net.ekenedian.leap_mobility.payment.domain.CustomerAccount;
import net.ekenedian.leap_mobility.payment.domain.PaymentRecord;
import net.ekenedian.leap_mobility.payment.messaging.CustomerPaymentMessage;
import net.ekenedian.leap_mobility.payment.repository.CustomerAccountRepository;
import net.ekenedian.leap_mobility.payment.repository.PaymentRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentApplicationServiceTest {

    @Mock
    private PaymentRecordRepository paymentRecordRepository;

    @Mock
    private CustomerAccountRepository customerAccountRepository;

    @InjectMocks
    private PaymentApplicationService paymentApplicationService;

    @Test
    void ignoresMessageWhenReferenceIsAlreadyInFinalState() {
        CustomerPaymentMessage message = message("TX-1", "ACC-1", "1200.00");
        PaymentRecord existingRecord = PaymentRecord.processing(message);
        existingRecord.markApplied();

        when(paymentRecordRepository.findByTransactionReferenceForUpdate("TX-1"))
                .thenReturn(Optional.of(existingRecord));

        paymentApplicationService.apply(message);

        verifyNoInteractions(customerAccountRepository);
        verify(paymentRecordRepository, never()).save(any(PaymentRecord.class));
    }

    @Test
    void appliesPaymentAndMarksRecordAsApplied() {
        CustomerPaymentMessage message = message("TX-2", "ACC-2", "2500.00");
        CustomerAccount account = new CustomerAccount("ACC-2", new BigDecimal("10000.00"));

        when(paymentRecordRepository.findByTransactionReferenceForUpdate("TX-2"))
                .thenReturn(Optional.empty());
        when(paymentRecordRepository.save(any(PaymentRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(customerAccountRepository.findByAccountNumberForUpdate("ACC-2"))
                .thenReturn(Optional.of(account));

        paymentApplicationService.apply(message);

        ArgumentCaptor<PaymentRecord> captor = ArgumentCaptor.forClass(PaymentRecord.class);
        verify(paymentRecordRepository).save(captor.capture());

        PaymentRecord storedRecord = captor.getValue();
        assertThat(storedRecord.getStatus().isFinalState()).isTrue();
        assertThat(account.getOutstandingBalance()).isEqualByComparingTo("7500.00");
    }

    private CustomerPaymentMessage message(String reference, String accountNumber, String amount) {
        return new CustomerPaymentMessage(
                new BigDecimal(amount),
                accountNumber,
                LocalDateTime.now(),
                reference
        );
    }
}
