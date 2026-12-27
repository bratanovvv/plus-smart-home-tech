package ru.yandex.practicum.collector.sensor;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.collector.sensor.dto.impl.ClimateSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.LightSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.MotionSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.SwitchSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.TemperatureSensorEvent;
import ru.yandex.practicum.kafka.telemetry.event.ClimateSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.LightSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.MotionSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.SwitchSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.TemperatureSensorAvro;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class SensorEventMapperTest {

    private final SensorEventMapper mapper = new SensorEventMapper();

    private static final Instant TIMESTAMP = Instant.parse("2024-08-06T15:11:24.157Z");

    @Test
    void shouldMapClimateSensorEvent() {
        ClimateSensorEvent event = new ClimateSensorEvent();
        event.setId("sensor.climate.1");
        event.setHubId("hub-1");
        event.setTimestamp(TIMESTAMP);
        event.setTemperatureC(22);
        event.setHumidity(40);
        event.setCo2Level(600);

        SensorEventAvro avro = mapper.map(event);

        assertThat(avro.getId()).isEqualTo("sensor.climate.1");
        assertThat(avro.getHubId()).isEqualTo("hub-1");
        assertThat(avro.getTimestamp()).isEqualTo(TIMESTAMP);
        assertThat(avro.getPayload()).isInstanceOf(ClimateSensorAvro.class);
        ClimateSensorAvro payload = (ClimateSensorAvro) avro.getPayload();
        assertThat(payload.getTemperatureC()).isEqualTo(22);
        assertThat(payload.getHumidity()).isEqualTo(40);
        assertThat(payload.getCo2Level()).isEqualTo(600);
    }

    @Test
    void shouldMapLightSensorEvent() {
        LightSensorEvent event = new LightSensorEvent();
        event.setId("sensor.light.3");
        event.setHubId("hub-2");
        event.setTimestamp(TIMESTAMP);
        event.setLinkQuality(75);
        event.setLuminosity(59);

        SensorEventAvro avro = mapper.map(event);

        assertThat(avro.getPayload()).isInstanceOf(LightSensorAvro.class);
        LightSensorAvro payload = (LightSensorAvro) avro.getPayload();
        assertThat(payload.getLinkQuality()).isEqualTo(75);
        assertThat(payload.getLuminosity()).isEqualTo(59);
    }

    @Test
    void shouldMapMotionSensorEvent() {
        MotionSensorEvent event = new MotionSensorEvent();
        event.setId("sensor.motion.1");
        event.setHubId("hub-1");
        event.setTimestamp(TIMESTAMP);
        event.setLinkQuality(80);
        event.setMotion(true);
        event.setVoltage(3000);

        SensorEventAvro avro = mapper.map(event);

        assertThat(avro.getPayload()).isInstanceOf(MotionSensorAvro.class);
        MotionSensorAvro payload = (MotionSensorAvro) avro.getPayload();
        assertThat(payload.getLinkQuality()).isEqualTo(80);
        assertThat(payload.getMotion()).isTrue();
        assertThat(payload.getVoltage()).isEqualTo(3000);
    }

    @Test
    void shouldMapSwitchSensorEvent() {
        SwitchSensorEvent event = new SwitchSensorEvent();
        event.setId("sensor.switch.1");
        event.setHubId("hub-1");
        event.setTimestamp(TIMESTAMP);
        event.setState(false);

        SensorEventAvro avro = mapper.map(event);

        assertThat(avro.getPayload()).isInstanceOf(SwitchSensorAvro.class);
        assertThat(((SwitchSensorAvro) avro.getPayload()).getState()).isFalse();
    }

    @Test
    void shouldMapTemperatureSensorEvent() {
        TemperatureSensorEvent event = new TemperatureSensorEvent();
        event.setId("sensor.temp.1");
        event.setHubId("hub-1");
        event.setTimestamp(TIMESTAMP);
        event.setTemperatureC(21);
        event.setTemperatureF(70);

        SensorEventAvro avro = mapper.map(event);

        // id/hubId/timestamp остаются в корне, payload содержит только температуры
        assertThat(avro.getId()).isEqualTo("sensor.temp.1");
        assertThat(avro.getHubId()).isEqualTo("hub-1");
        assertThat(avro.getTimestamp()).isEqualTo(TIMESTAMP);
        assertThat(avro.getPayload()).isInstanceOf(TemperatureSensorAvro.class);
        TemperatureSensorAvro payload = (TemperatureSensorAvro) avro.getPayload();
        assertThat(payload.getTemperatureC()).isEqualTo(21);
        assertThat(payload.getTemperatureF()).isEqualTo(70);
    }

    @Test
    void shouldFallbackToNowWhenTimestampMissing() {
        SwitchSensorEvent event = new SwitchSensorEvent();
        event.setId("s");
        event.setHubId("h");
        event.setTimestamp(null);
        event.setState(true);

        SensorEventAvro avro = mapper.map(event);

        assertThat(avro.getTimestamp()).isNotNull().isBeforeOrEqualTo(Instant.now());
    }
}
