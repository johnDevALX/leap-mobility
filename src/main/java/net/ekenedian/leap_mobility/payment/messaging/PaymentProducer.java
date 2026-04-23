package net.ekenedian.leap_mobility.payment.messaging;

import lombok.RequiredArgsConstructor;
import net.ekenedian.leap_mobility.payment.config.AppProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentProducer {

    private final KafkaTemplate<String, CustomerPaymentMessage> kafkaTemplate;
    private final AppProperty appProperty;

    public void publish(CustomerPaymentMessage message) {
        kafkaTemplate.send(appProperty.getPaymentTopic(), message.transactionReference(), message);
    }
}
