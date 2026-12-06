package nl.hkstwk.jmssenderhelperapplication.runner;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import jakarta.jms.Destination;
import jakarta.jms.MessageProducer;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nl.hkstwk.jmssenderhelperapplication.config.JmsConfigProperties;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jms.core.JmsTemplate;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@RequiredArgsConstructor
public class JmsRunner implements CommandLineRunner {

    private final JmsTemplate jmsTemplate;
    private final JmsConfigProperties jmsProperties;

    @Override
    public void run(String @NonNull ... args) {

        Map<String, Object> headers = Map.of("source", jmsProperties.getSource());
        List<String> payloads = readPayloads(args);

        List<String> messageIds = jmsTemplate.execute((Session session) -> {
            Destination destination = jmsTemplate.getDestinationResolver().resolveDestinationName(
                    session, jmsProperties.getDestination(), jmsTemplate.isPubSubDomain());
            MessageProducer producer = session.createProducer(destination);

            List<String> ids = new ArrayList<>(payloads.size());
            for (String payload : payloads) {
                TextMessage message = session.createTextMessage(payload);
                headers.forEach((key, value) -> {
                    try {
                        message.setObjectProperty(key, value);
                    } catch (Exception e) {
                        throw new IllegalStateException("Failed to set header [" + key + "]", e);
                    }
                });
                producer.send(message);
                ids.add(message.getJMSMessageID());
            }
            return ids;
        });

        log.info("Messages sent successfully to [{}], count=[{}], messageIds=[{}]",
                jmsProperties.getDestination(), Objects.requireNonNull(messageIds).size(), messageIds);
    }

    private List<String> readPayloads(String... args) {
        String payload = setPayload(args);

        try {
            JsonNode node = new ObjectMapper().readTree(payload);
            if (node.isArray()) {
                List<String> payloads = new ArrayList<>(node.size());
                for (JsonNode element : node) {
                    payloads.add(element.toString());
                }
                return payloads;
            }
        } catch (JacksonException e) {
            throw new IllegalStateException("Failed to parse message resource as JSON", e);
        }

        return List.of(payload);
    }

    private String setPayload(String ...args) {
        Resource resource = args.length > 0
                ? new ClassPathResource(args[0])
                : jmsProperties.getMessageResource();

        if (!resource.exists()) {
            throw new RuntimeException("Message resource does not exist");
        }

        try {
            return new String(resource.getInputStream().readAllBytes());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read message resource", e);
        }
    }
}
