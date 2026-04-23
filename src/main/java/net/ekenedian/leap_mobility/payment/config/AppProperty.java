package net.ekenedian.leap_mobility.payment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(value = "app")
@Data
public class AppProperty {
    private String paymentTopic;
}
