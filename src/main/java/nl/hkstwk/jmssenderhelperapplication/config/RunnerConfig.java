package nl.hkstwk.jmssenderhelperapplication.config;

import nl.hkstwk.jmssenderhelperapplication.runner.JmsRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.core.JmsTemplate;

@Configuration
public class RunnerConfig {

    @Bean
    JmsRunner jmsRunner(JmsTemplate jmsTemplate, JmsConfigProperties jmsProperties) {
        return new JmsRunner(jmsTemplate, jmsProperties);
    }
}
