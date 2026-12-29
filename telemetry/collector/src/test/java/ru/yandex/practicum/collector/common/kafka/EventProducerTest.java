package ru.yandex.practicum.collector.common.kafka;

import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.producer.MockProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.errors.TimeoutException;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.collector.common.exception.EventPublishingException;
import ru.yandex.practicum.kafka.serializer.GeneralAvroSerializer;
import ru.yandex.practicum.kafka.telemetry.event.DeviceRemovedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EventProducerTest {

    private static final Instant TIMESTAMP = Instant.parse("2024-08-06T15:11:24.157Z");

    private static HubEventAvro hubEvent() {
        return HubEventAvro.newBuilder()
                .setHubId("hub-1")
                .setTimestamp(TIMESTAMP)
                .setPayload(DeviceRemovedEventAvro.newBuilder().setId("sensor.light.3").build())
                .build();
    }

    @Test
    void shouldSendEventToTopicWithHubIdKeyAndEventTimestamp() {
        MockProducer<String, SpecificRecordBase> mockProducer =
                new MockProducer<>(true, new StringSerializer(), new GeneralAvroSerializer());
        EventProducer eventProducer = new EventProducer(mockProducer);

        HubEventAvro event = hubEvent();
        eventProducer.send("telemetry.hubs.v1", "hub-1", TIMESTAMP, event);

        assertThat(mockProducer.history()).hasSize(1);
        ProducerRecord<String, SpecificRecordBase> record = mockProducer.history().get(0);
        assertThat(record.topic()).isEqualTo("telemetry.hubs.v1");
        assertThat(record.key()).isEqualTo("hub-1");
        assertThat(record.value()).isEqualTo(event);
        assertThat(record.timestamp()).isEqualTo(TIMESTAMP.toEpochMilli());
    }

    @Test
    void shouldThrowWhenDeliveryFails() {
        @SuppressWarnings("unchecked")
        Producer<String, SpecificRecordBase> producer = mock(Producer.class);
        when(producer.send(any(ProducerRecord.class)))
                .thenReturn(CompletableFuture.failedFuture(
                        new TimeoutException("Topic telemetry.hubs.v1 not present in metadata after 10000 ms.")));
        EventProducer eventProducer = new EventProducer(producer);

        assertThatThrownBy(() -> eventProducer.send("telemetry.hubs.v1", "hub-1", TIMESTAMP, hubEvent()))
                .isInstanceOf(EventPublishingException.class)
                .hasMessage("Ошибка отправки в Kafka")
                .hasCauseInstanceOf(TimeoutException.class);
    }

    @Test
    void shouldWrapSyncSendFailure() {
        @SuppressWarnings("unchecked")
        Producer<String, SpecificRecordBase> producer = mock(Producer.class);
        when(producer.send(any(ProducerRecord.class)))
                .thenThrow(new TimeoutException("таймаут получения метаданных"));
        EventProducer eventProducer = new EventProducer(producer);

        assertThatThrownBy(() -> eventProducer.send("telemetry.hubs.v1", "hub-1", TIMESTAMP, hubEvent()))
                .isInstanceOf(EventPublishingException.class)
                .hasMessage("Не удалось отправить событие в Kafka")
                .hasCauseInstanceOf(TimeoutException.class);
    }

    @Test
    void shouldCloseProducerOnShutdown() {
        MockProducer<String, SpecificRecordBase> mockProducer =
                new MockProducer<>(true, new StringSerializer(), new GeneralAvroSerializer());
        EventProducer eventProducer = new EventProducer(mockProducer);

        eventProducer.send("telemetry.hubs.v1", "hub-1", TIMESTAMP, hubEvent());
        eventProducer.shutdown();

        assertThat(mockProducer.closed()).isTrue();
    }
}
