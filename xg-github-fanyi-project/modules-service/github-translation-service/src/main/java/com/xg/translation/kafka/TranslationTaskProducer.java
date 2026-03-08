package com.xg.translation.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TranslationTaskProducer {

    private static final String TOPIC = "translation.task.created";

    private final KafkaTemplate<String, String> kafkaTemplate;

    /**
     * 发送翻译任务 ID 到 Kafka
     */
    public void sendTask(Long taskId) {
        kafkaTemplate.send(TOPIC, taskId.toString());
        log.info("[Kafka] 翻译任务已投递 taskId={}", taskId);
    }
}
