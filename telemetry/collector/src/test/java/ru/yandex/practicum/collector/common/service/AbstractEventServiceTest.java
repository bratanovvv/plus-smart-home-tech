package ru.yandex.practicum.collector.common.service;

import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.producer.MockProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.collector.common.dto.DeviceEvent;
import ru.yandex.practicum.collector.common.kafka.EventProducer;
import ru.yandex.practicum.collector.common.mapper.EventMapper;
import ru.yandex.practicum.kafka.serializer.GeneralAvroSerializer;
import ru.yandex.practicum.kafka.telemetry.event.DeviceRemovedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AbstractEventServiceTest {

    private static final Instant TIMESTAMP = Instant.parse("2024-08-06T15:11:24.157Z");

    private final MockProducer<String, SpecificRecordBase> mockProducer =
            new MockProducer<>(true, new StringSerializer(), new GeneralAvroSerializer());

    @Test
    void shouldSendMappedEventToTopicWithHubIdKey() {
        HubEventAvro avro = HubEventAvro.newBuilder()
                .setHubId("hub-1")
                .setTimestamp(TIMESTAMP)
                .setPayload(DeviceRemovedEventAvro.newBuilder().setId("sensor-1").build())
                .build();
        TestEventService service =
                new TestEventService(event -> avro, new EventProducer(mockProducer));
        DeviceEvent event = new TestDeviceEvent();
        event.setHubId("hub-1");

        service.collect(event);

        assertThat(mockProducer.history()).hasSize(1);
        ProducerRecord<String, SpecificRecordBase> record = mockProducer.history().get(0);
        assertThat(record.topic()).isEqualTo("telemetry.hubs.v1");
        assertThat(record.key()).isEqualTo("hub-1");
        assertThat(record.value()).isEqualTo(avro);
    }

    private static final class TestEventService extends AbstractEventService<DeviceEvent, HubEventAvro> {

        private TestEventService(EventMapper<DeviceEvent, HubEventAvro> mapper,
                                 EventProducer producer) {
            super(mapper, producer, "telemetry.hubs.v1");
        }
    }

    private static final class TestDeviceEvent extends DeviceEvent {
    }
}
