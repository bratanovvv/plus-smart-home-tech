package ru.yandex.practicum.collector.common.kafka;

import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.producer.Callback;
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
import static org.assertj.core.api.Assertions.assertThatCode;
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
    void shouldSendEventToTopicWithHubIdKey() {
        MockProducer<String, SpecificRecordBase> mockProducer =
                new MockProducer<>(true, new StringSerializer(), new GeneralAvroSerializer());
        EventProducer eventProducer = new EventProducer(mockProducer);

        HubEventAvro event = hubEvent();
        eventProducer.send("telemetry.hubs.v1", "hub-1", event);

        assertThat(mockProducer.history()).hasSize(1);
        ProducerRecord<String, SpecificRecordBase> record = mockProducer.history().get(0);
        assertThat(record.topic()).isEqualTo("telemetry.hubs.v1");
        assertThat(record.key()).isEqualTo("hub-1");
        assertThat(record.value()).isEqualTo(event);
    }

    @Test
    void shouldLogDeliveryFailureWithoutThrowing() {
        MockProducer<String, SpecificRecordBase> mockProducer =
                new MockProducer<>(false, new StringSerializer(), new GeneralAvroSerializer());
        EventProducer eventProducer = new EventProducer(mockProducer);

        assertThatCode(() -> eventProducer.send("telemetry.hubs.v1", "hub-1", hubEvent()))
                .doesNotThrowAnyException();
        // доставка завершается ошибкой уже после ответа на HTTP-запрос
        assertThat(mockProducer.errorNext(new TimeoutException("брокер недоступен"))).isTrue();
    }

    @Test
    void shouldWrapSyncSendFailureWithContext() {
        @SuppressWarnings("unchecked")
        Producer<String, SpecificRecordBase> producer = mock(Producer.class);
        when(producer.send(any(ProducerRecord.class), any(Callback.class)))
                .thenThrow(new TimeoutException("таймаут получения метаданных"));
        EventProducer eventProducer = new EventProducer(producer);

        assertThatThrownBy(() -> eventProducer.send("telemetry.hubs.v1", "hub-1", hubEvent()))
                .isInstanceOf(EventPublishingException.class)
                .hasMessage("Не удалось отправить событие в Kafka");
    }

    @Test
    void shouldPropagateCallbackFailureAsPublishingException() {
        // kafka-clients при ошибках ApiException (таймаут метаданных и т.п.)
        // не бросает исключение из send(), а вызывает callback и возвращает failed Future
        @SuppressWarnings("unchecked")
        Producer<String, SpecificRecordBase> producer = mock(Producer.class);
        when(producer.send(any(ProducerRecord.class), any(Callback.class))).thenAnswer(invocation -> {
            Callback callback = invocation.getArgument(1);
            callback.onCompletion(null,
                    new TimeoutException("Topic telemetry.hubs.v1 not present in metadata after 10000 ms."));
            return new CompletableFuture<org.apache.kafka.clients.producer.RecordMetadata>();
        });
        EventProducer eventProducer = new EventProducer(producer);

        assertThatThrownBy(() -> eventProducer.send("telemetry.hubs.v1", "hub-1", hubEvent()))
                .isInstanceOf(EventPublishingException.class)
                .hasMessageContaining("Продюсер не смог принять событие")
                .hasMessageContaining("not present in metadata");
    }

    @Test
    void shouldCloseProducerOnShutdown() {
        MockProducer<String, SpecificRecordBase> mockProducer =
                new MockProducer<>(true, new StringSerializer(), new GeneralAvroSerializer());
        EventProducer eventProducer = new EventProducer(mockProducer);

        eventProducer.send("telemetry.hubs.v1", "hub-1", hubEvent());
        eventProducer.shutdown();

        assertThat(mockProducer.closed()).isTrue();
    }
}
