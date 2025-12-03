package zindol.insane.rabbitmq.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import zindol.insane.rabbitmq.dto.SampleMessage;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExchangeProducerTest {

    private RabbitTemplate rabbitTemplate;
    private ObjectMapper objectMapper;
    private ExchangeProducer producer;

    @BeforeEach
    void setUp() {
        rabbitTemplate = mock(RabbitTemplate.class);
        objectMapper = new ObjectMapper();
        // Java 8 날짜/시간 지원 추가
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        producer = new ExchangeProducer(rabbitTemplate, objectMapper);

        // private 필드 'exchangeName'에 테스트용 값 주입
        ReflectionTestUtils.setField(producer, "exchangeName", "test-exchange");
    }

    @Test
    void send_serializesAndSendsMessage() throws Exception {
        final String text = "hello unit";
        producer.send(text);

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(rabbitTemplate, times(1)).send(anyString(), anyString(), captor.capture());

        Message sent = captor.getValue();
        assertNotNull(sent);
        assertEquals("application/json", sent.getMessageProperties().getContentType());
        assertEquals(StandardCharsets.UTF_8.name(), sent.getMessageProperties().getContentEncoding());

        byte[] body = sent.getBody();
        // validate JSON contains message text
        String json = new String(body, StandardCharsets.UTF_8);
        assertTrue(json.contains(text));
    }

    @Test
    void send_throwsAmqpException_onJsonProcessingError() throws Exception {
        // Create an ObjectMapper that throws on write
        ObjectMapper badMapper = mock(ObjectMapper.class);
        when(badMapper.writeValueAsBytes(any())).thenThrow(new JsonProcessingException("boom") {
        });

        ExchangeProducer p = new ExchangeProducer(rabbitTemplate, badMapper);

        assertThrows(org.springframework.amqp.AmqpException.class, () -> p.send(SampleMessage.create("x")));
    }
}

