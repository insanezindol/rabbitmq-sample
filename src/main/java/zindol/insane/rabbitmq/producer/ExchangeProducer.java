package zindol.insane.rabbitmq.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import zindol.insane.rabbitmq.dto.SampleMessage;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExchangeProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;

    public void send(SampleMessage message) {
        try {
            log.info("Sending message to exchange '{}': {}", exchangeName, message);
            byte[] payload = objectMapper.writeValueAsBytes(message);
            MessageProperties props = new MessageProperties();
            props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
            props.setContentEncoding(StandardCharsets.UTF_8.name());
            props.setContentLength(payload.length);
            Message amqpMessage = new Message(payload, props);
            // fanout exchange: routing key ignored; provide empty string
            rabbitTemplate.send(exchangeName, "", amqpMessage);
        } catch (JsonProcessingException e) {
            throw new AmqpException("Failed to serialize message to JSON", e);
        }
    }

    // convenience
    public void send(String text) {
        send(SampleMessage.create(text));
    }

}
