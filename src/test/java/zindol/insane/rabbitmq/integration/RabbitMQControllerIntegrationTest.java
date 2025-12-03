package zindol.insane.rabbitmq.integration;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;
import zindol.insane.rabbitmq.controller.RabbitMQController;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
@TestPropertySource(properties = "spring.rabbitmq.listener.simple.auto-startup=false")
@Import(RabbitMQControllerIntegrationTest.TestMocksConfig.class)
class RabbitMQControllerIntegrationTest {

    @Autowired
    private RabbitMQController controller;

    @Autowired
    private RabbitTemplate rabbitTemplate; // mocked in TestMocksConfig

    @Test
    void sendMessage_integration_sendsToRabbitTemplate() throws Exception {
        String payload = "integration message";

        ResponseEntity<String> resp = controller.sendMessage(payload);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody()).isEqualTo("메시지 전송 완료: " + payload);

        // ExchangeProducer -> RabbitTemplate.send 호출 확인
        verify(rabbitTemplate, times(1)).send(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void healthCheck_integration() throws Exception {
        ResponseEntity<String> resp = controller.healthCheck();
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody()).isEqualTo("RabbitMQ Producer/Consumer 서비스 실행 중");
    }

    @TestConfiguration
    static class TestMocksConfig {
        @Bean
        public RabbitTemplate rabbitTemplate() {
            return Mockito.mock(RabbitTemplate.class);
        }

        @Bean
        public ConnectionFactory connectionFactory() {
            return Mockito.mock(ConnectionFactory.class);
        }
    }
}
