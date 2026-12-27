package ru.yandex.practicum.collector;

import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import ru.yandex.practicum.collector.common.config.CollectorKafkaProperties;
import ru.yandex.practicum.collector.common.config.CollectorTopicsProperties;
import ru.yandex.practicum.collector.hub.HubEventService;
import ru.yandex.practicum.collector.hub.dto.impl.DeviceRemovedEvent;
import ru.yandex.practicum.collector.sensor.SensorEventService;
import ru.yandex.practicum.collector.sensor.dto.impl.SwitchSensorEvent;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.SwitchSensorAvro;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@SpringBootTest(properties = {
        "KAFKA_BOOTSTRAP_SERVERS=localhost:9092",
        "TELEMETRY_SENSORS_TOPIC=telemetry.sensors.v1",
        "TELEMETRY_HUBS_TOPIC=telemetry.hubs.v1"
})
class CollectorAppTest {

    @MockBean
    private Producer<String, SpecificRecordBase> producer;

    @Autowired
    private SensorEventService sensorEventService;

    @Autowired
    private HubEventService hubEventService;

    @Autowired
    private CollectorKafkaProperties kafkaProperties;

    @Autowired
    private CollectorTopicsProperties topicsProperties;

    @Test
    void contextShouldBindKafkaConfigurationFromEnvironmentPlaceholders() {
        assertThat(kafkaProperties.bootstrapServers()).isEqualTo("localhost:9092");
        assertThat(topicsProperties.sensorsTopic()).isEqualTo("telemetry.sensors.v1");
        assertThat(topicsProperties.hubsTopic()).isEqualTo("telemetry.hubs.v1");
    }

    @Test
    void sensorEventShouldGoToConfiguredTopicWithHubIdKey() {
        SwitchSensorEvent event = new SwitchSensorEvent();
        event.setId("sensor.switch.1");
        event.setHubId("hub-1");
        event.setState(true);

        sensorEventService.collect(event);

        ProducerRecord<String, SpecificRecordBase> record = capturedRecord();
        assertThat(record.topic()).isEqualTo("telemetry.sensors.v1");
        assertThat(record.key()).isEqualTo("hub-1");
        assertThat(record.value()).isInstanceOf(SensorEventAvro.class);
        SensorEventAvro avro = (SensorEventAvro) record.value();
        assertThat(avro.getId()).isEqualTo("sensor.switch.1");
        assertThat(avro.getHubId()).isEqualTo("hub-1");
        assertThat(avro.getTimestamp()).isNotNull();
        assertThat(avro.getPayload()).isInstanceOf(SwitchSensorAvro.class);
        assertThat(((SwitchSensorAvro) avro.getPayload()).getState()).isTrue();
    }

    @Test
    void hubEventShouldGoToConfiguredTopicWithHubIdKey() {
        DeviceRemovedEvent event = new DeviceRemovedEvent();
        event.setHubId("hub-2");
        event.setId("sensor.light.3");

        hubEventService.collect(event);

        ProducerRecord<String, SpecificRecordBase> record = capturedRecord();
        assertThat(record.topic()).isEqualTo("telemetry.hubs.v1");
        assertThat(record.key()).isEqualTo("hub-2");
        assertThat(record.value()).isInstanceOf(HubEventAvro.class);
        assertThat(((HubEventAvro) record.value()).getHubId()).isEqualTo("hub-2");
        assertThat(((HubEventAvro) record.value()).getTimestamp()).isNotNull();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private ProducerRecord<String, SpecificRecordBase> capturedRecord() {
        ArgumentCaptor<ProducerRecord<String, SpecificRecordBase>> captor =
                ArgumentCaptor.forClass((Class) ProducerRecord.class);
        verify(producer).send(captor.capture(), any());
        return captor.getValue();
    }
}
