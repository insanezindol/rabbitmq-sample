package zindol.insane.rabbitmq.service;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import zindol.insane.rabbitmq.producer.ExchangeProducer;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class RabbitMQServiceTest {

    @Test
    void sendMessage_callsProducerSend() {
        // Arrange
        ExchangeProducer mockProducer = Mockito.mock(ExchangeProducer.class);
        RabbitMQService service = new RabbitMQService(mockProducer);

        // Act
        String message = "hello world";
        service.sendMessage(message);

        // Assert
        verify(mockProducer, times(1)).send(message);
    }
}

