package net.ekenedian.leap_mobility.payment.messaging;

import lombok.RequiredArgsConstructor;
import net.ekenedian.leap_mobility.payment.service.PaymentApplicationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentConsumer {

    private final PaymentApplicationService paymentApplicationService;


    @KafkaListener(topics = "${app.payment-topic}")
    public void consume(CustomerPaymentMessage message) {
        paymentApplicationService.apply(message);
    }
}
