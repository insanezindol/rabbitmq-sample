package zindol.insane.rabbitmq.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import zindol.insane.rabbitmq.service.RabbitMQService;

import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RabbitMQControllerTest {

    private MockMvc mockMvc;

    private RabbitMQService rabbitMQService;

    @BeforeEach
    void setUp() {
        rabbitMQService = Mockito.mock(RabbitMQService.class);
        RabbitMQController controller = new RabbitMQController(rabbitMQService);

        // 한글(UTF-8) 응답이 깨지는 문제를 방지하기 위해 UTF-8 StringHttpMessageConverter를 등록
        StringHttpMessageConverter stringConverter = new StringHttpMessageConverter(StandardCharsets.UTF_8);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(stringConverter)
                .build();
    }

    @Test
    void healthCheck_returnsOk() throws Exception {
        mockMvc.perform(get("/api/rabbitmq/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("RabbitMQ Producer/Consumer 서비스 실행 중"));
    }

    @Test
    void sendMessage_callsServiceAndReturnsMessage() throws Exception {
        String payload = "hello from test";

        mockMvc.perform(post("/api/rabbitmq/send")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(payload)
                        .characterEncoding(StandardCharsets.UTF_8.name()))
                .andExpect(status().isOk())
                .andExpect(content().string("메시지 전송 완료: " + payload));

        verify(rabbitMQService, times(1)).sendMessage(payload);
        verifyNoMoreInteractions(rabbitMQService);
    }

    @Test
    void sendBatchMessages_callsServiceMultipleTimes() throws Exception {
        int count = 3;

        mockMvc.perform(post("/api/rabbitmq/send/batch?count=" + count)
                        .characterEncoding(StandardCharsets.UTF_8.name()))
                .andExpect(status().isOk())
                .andExpect(content().string(count + "개의 메시지 전송 완료"));

        verify(rabbitMQService, times(count)).sendMessage(org.mockito.ArgumentMatchers.anyString());
    }
}
