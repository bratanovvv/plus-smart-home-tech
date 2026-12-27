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
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
public class EventProducer {

    private final Producer<String, SpecificRecordBase> producer;

    public EventProducer(Producer<String, SpecificRecordBase> producer) {
        this.producer = producer;
    }

    public void send(String topic, String hubId, SpecificRecordBase event) {
        String eventType = event.getClass().getSimpleName();
        AtomicReference<Exception> immediateFailure = new AtomicReference<>();
        try {
            producer.send(new ProducerRecord<>(topic, hubId, event), (metadata, exception) -> {
                if (exception != null) {
                    log.error("Событие {} (hubId={}) не доставлено в топик {}: {}",
                            eventType, hubId, topic, exception.getMessage(), exception);
                    immediateFailure.compareAndSet(null, exception);
                } else if (log.isDebugEnabled()) {
                    log.debug("Событие {} (hubId={}) записано в топик {}: партиция {}, offset {}",
                            eventType, hubId, topic, metadata.partition(), metadata.offset());
                }
            });
        } catch (KafkaException | IllegalStateException e) {
            log.error("Ошибка при отправке события {} (hubId={}) в топик {}", eventType, hubId, topic, e);
            throw new EventPublishingException("Не удалось отправить событие в Kafka", e);
        }
        Exception failure = immediateFailure.get();
        if (failure != null) {
            throw new EventPublishingException("Продюсер не смог принять событие: " + failure.getMessage(), failure);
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
