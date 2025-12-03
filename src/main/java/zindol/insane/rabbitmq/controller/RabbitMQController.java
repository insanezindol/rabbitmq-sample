package zindol.insane.rabbitmq.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import zindol.insane.rabbitmq.service.RabbitMQService;

@RestController
@RequestMapping("/api/rabbitmq")
@RequiredArgsConstructor
public class RabbitMQController {

    private final RabbitMQService rabbitMQService;

    /**
     * 간단한 메시지 전송
     */
    @PostMapping("/send")
    public ResponseEntity<String> sendMessage(@RequestBody String text) {
        rabbitMQService.sendMessage(text);
        return ResponseEntity.ok("메시지 전송 완료: " + text);
    }

    /**
     * 여러 메시지 한번에 전송
     */
    @PostMapping("/send/batch")
    public ResponseEntity<String> sendBatchMessages(@RequestParam int count) {
        for (int i = 1; i <= count; i++) {
            rabbitMQService.sendMessage("테스트 메시지 " + i);
        }
        return ResponseEntity.ok(count + "개의 메시지 전송 완료");
    }

    /**
     * Health Check
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("RabbitMQ Producer/Consumer 서비스 실행 중");
    }

}
