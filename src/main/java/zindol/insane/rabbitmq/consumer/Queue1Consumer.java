package zindol.insane.rabbitmq.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import zindol.insane.rabbitmq.dto.SampleMessage;

import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class Queue1Consumer {

    private final ObjectMapper objectMapper;

    @RabbitListener(queues = "${rabbitmq.queue.names[0]}")
    public void onMessage(Message message) throws IOException {
        SampleMessage msg = objectMapper.readValue(message.getBody(), SampleMessage.class);
        log.info("[queue1] Received message: id={}, message='{}', timestamp={}, priority={}", msg.getId(), msg.getMessage(), msg.getTimestamp(), msg.getPriority());
    }
}
