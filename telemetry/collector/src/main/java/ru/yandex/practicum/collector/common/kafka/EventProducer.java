package ru.yandex.practicum.collector.common.kafka;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.KafkaException;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.collector.common.exception.EventPublishingException;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
public class EventProducer {

    private final Producer<String, SpecificRecordBase> producer;

    public EventProducer(Producer<String, SpecificRecordBase> producer) {
        this.producer = producer;
    }

    public void send(String topic, String hubId, Instant timestamp, SpecificRecordBase event) {
        ProducerRecord<String, SpecificRecordBase> record =
                new ProducerRecord<>(topic, null, timestamp.toEpochMilli(), hubId, event);
        try {
            producer.send(record).get(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EventPublishingException("Отправка события в Kafka прервана", e);
        } catch (ExecutionException e) {
            throw new EventPublishingException("Ошибка отправки в Kafka", e.getCause());
        } catch (TimeoutException | KafkaException | IllegalStateException e) {
            throw new EventPublishingException("Не удалось отправить событие в Kafka", e);
        }
    }

    @PreDestroy
    public void shutdown() {
        try {
            producer.close(Duration.ofSeconds(5));
        } catch (KafkaException e) {
            log.error("Не удалось корректно закрыть Kafka-продюсер", e);
        }
    }
}
