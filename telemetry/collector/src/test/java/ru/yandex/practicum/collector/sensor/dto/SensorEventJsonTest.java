package ru.yandex.practicum.collector.sensor.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.collector.sensor.dto.impl.ClimateSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.LightSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.MotionSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.SwitchSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.TemperatureSensorEvent;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SensorEventJsonTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void shouldDeserializeLightSensorEvent() throws Exception {
        String json = """
                {"id":"sensor.light.3","hubId":"hub-2","timestamp":"2024-08-06T15:11:24.157Z",
                 "linkQuality":75,"luminosity":59,"type":"LIGHT_SENSOR_EVENT"}
                """;

        SensorEvent event = objectMapper.readValue(json, SensorEvent.class);

        assertThat(event).isInstanceOf(LightSensorEvent.class);
        LightSensorEvent light = (LightSensorEvent) event;
        assertThat(light.getId()).isEqualTo("sensor.light.3");
        assertThat(light.getHubId()).isEqualTo("hub-2");
        assertThat(light.getTimestamp()).isEqualTo(Instant.parse("2024-08-06T15:11:24.157Z"));
        assertThat(light.getLinkQuality()).isEqualTo(75);
        assertThat(light.getLuminosity()).isEqualTo(59);
        assertThat(light.getType()).isEqualTo(SensorEventType.LIGHT_SENSOR_EVENT);
    }

    @Test
    void shouldDeserializeClimateSensorEvent() throws Exception {
        String json = """
                {"id":"sensor.climate.1","hubId":"hub-1","timestamp":"2024-08-06T15:11:24.157Z",
                 "temperatureC":22,"humidity":40,"co2Level":600,"type":"CLIMATE_SENSOR_EVENT"}
                """;

        SensorEvent event = objectMapper.readValue(json, SensorEvent.class);

        assertThat(event).isInstanceOf(ClimateSensorEvent.class);
        ClimateSensorEvent climate = (ClimateSensorEvent) event;
        assertThat(climate.getTemperatureC()).isEqualTo(22);
        assertThat(climate.getHumidity()).isEqualTo(40);
        assertThat(climate.getCo2Level()).isEqualTo(600);
    }

    @Test
    void shouldDeserializeMotionSensorEvent() throws Exception {
        String json = """
                {"id":"sensor.motion.1","hubId":"hub-1","timestamp":"2024-08-06T15:11:24.157Z",
                 "linkQuality":80,"motion":true,"voltage":3000,"type":"MOTION_SENSOR_EVENT"}
                """;

        SensorEvent event = objectMapper.readValue(json, SensorEvent.class);

        assertThat(event).isInstanceOf(MotionSensorEvent.class);
        MotionSensorEvent motion = (MotionSensorEvent) event;
        assertThat(motion.getLinkQuality()).isEqualTo(80);
        assertThat(motion.getMotion()).isTrue();
        assertThat(motion.getVoltage()).isEqualTo(3000);
    }

    @Test
    void shouldDeserializeSwitchSensorEvent() throws Exception {
        String json = """
                {"id":"sensor.switch.4356","hubId":"hub-1","timestamp":"2024-08-06T17:54:03.129Z",
                 "state":true,"type":"SWITCH_SENSOR_EVENT"}
                """;

        SensorEvent event = objectMapper.readValue(json, SensorEvent.class);

        assertThat(event).isInstanceOf(SwitchSensorEvent.class);
        assertThat(((SwitchSensorEvent) event).getState()).isTrue();
    }

    @Test
    void shouldDeserializeTemperatureSensorEvent() throws Exception {
        String json = """
                {"id":"sensor.temp.1","hubId":"hub-1","timestamp":"2024-08-06T15:11:24.157Z",
                 "temperatureC":21,"temperatureF":70,"type":"TEMPERATURE_SENSOR_EVENT"}
                """;

        SensorEvent event = objectMapper.readValue(json, SensorEvent.class);

        assertThat(event).isInstanceOf(TemperatureSensorEvent.class);
        TemperatureSensorEvent temperature = (TemperatureSensorEvent) event;
        assertThat(temperature.getTemperatureC()).isEqualTo(21);
        assertThat(temperature.getTemperatureF()).isEqualTo(70);
    }

    @Test
    void shouldLeaveTimestampNullWhenAbsent() throws Exception {
        String json = """
                {"id":"s","hubId":"h","type":"SWITCH_SENSOR_EVENT","state":true}
                """;

        SensorEvent event = objectMapper.readValue(json, SensorEvent.class);

        // дефолтное время подставляет SensorEventMapper (см. SensorEventMapperTest)
        assertThat(event.getTimestamp()).isNull();
    }

    @Test
    void shouldSerializeWithTypeDiscriminator() throws Exception {
        SwitchSensorEvent event = new SwitchSensorEvent();
        event.setId("s");
        event.setHubId("h");
        event.setState(true);

        String json = objectMapper.writeValueAsString(event);

        assertThat(json).contains("\"type\":\"SWITCH_SENSOR_EVENT\"");
        assertThat(json).contains("\"state\":true");
    }

    @Test
    void shouldRejectUnknownType() {
        String json = """
                {"id":"s","hubId":"h","type":"UNKNOWN"}
                """;

        assertThatThrownBy(() -> objectMapper.readValue(json, SensorEvent.class))
                .isInstanceOf(com.fasterxml.jackson.databind.exc.InvalidTypeIdException.class);
    }

    @Test
    void shouldRejectMissingType() {
        String json = """
                {"id":"s","hubId":"h"}
                """;

        assertThatThrownBy(() -> objectMapper.readValue(json, SensorEvent.class))
                .isInstanceOf(com.fasterxml.jackson.databind.exc.InvalidTypeIdException.class);
    }
}
