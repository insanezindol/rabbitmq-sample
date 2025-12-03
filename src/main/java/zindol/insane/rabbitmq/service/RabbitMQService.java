package zindol.insane.rabbitmq.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import zindol.insane.rabbitmq.producer.ExchangeProducer;

@Slf4j
@Service
@RequiredArgsConstructor
public class RabbitMQService {

    private final ExchangeProducer exchangeProducer;


    public void sendMessage(String text) {
        exchangeProducer.send(text);
    }

}
