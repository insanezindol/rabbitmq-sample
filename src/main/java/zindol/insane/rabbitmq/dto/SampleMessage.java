package zindol.insane.rabbitmq.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SampleMessage {

    private String id;
    private String message;
    private LocalDateTime timestamp;
    private int priority;

    public static SampleMessage create(String message) {
        return SampleMessage.builder()
                .id(java.util.UUID.randomUUID().toString())
                .message(message)
                .timestamp(LocalDateTime.now())
                .priority(1)
                .build();
    }

}
