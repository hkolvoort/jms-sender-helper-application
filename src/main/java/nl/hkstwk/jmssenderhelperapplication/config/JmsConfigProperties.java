package nl.hkstwk.jmssenderhelperapplication.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

@Setter
@Getter
@Configuration
@ConfigurationProperties(prefix = "jms.config")
public class JmsConfigProperties {
    private String source = "jms-sender";
    private String destination = "IN_Q";
    private Resource messageResource = new ClassPathResource("messages/order-messages.json");
}
