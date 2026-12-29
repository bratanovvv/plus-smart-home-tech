package ru.yandex.practicum.collector.sensor;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.collector.common.mapper.EventMapper;
import ru.yandex.practicum.collector.sensor.dto.SensorEvent;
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

@Component
public class SensorEventMapper implements EventMapper<SensorEvent, SensorEventAvro> {

    @Override
    public SensorEventAvro map(SensorEvent event) {
        Instant timestamp = event.getTimestamp() == null ? Instant.now() : event.getTimestamp();
        return SensorEventAvro.newBuilder()
                .setId(event.getId())
                .setHubId(event.getHubId())
                .setTimestamp(timestamp)
                .setPayload(mapPayload(event))
                .build();
    }

    private Object mapPayload(SensorEvent event) {
        return switch (event) {
            case ClimateSensorEvent e -> ClimateSensorAvro.newBuilder()
                    .setTemperatureC(e.getTemperatureC())
                    .setHumidity(e.getHumidity())
                    .setCo2Level(e.getCo2Level())
                    .build();
            case LightSensorEvent e -> LightSensorAvro.newBuilder()
                    .setLinkQuality(e.getLinkQuality())
                    .setLuminosity(e.getLuminosity())
                    .build();
            case MotionSensorEvent e -> MotionSensorAvro.newBuilder()
                    .setLinkQuality(e.getLinkQuality())
                    .setMotion(e.getMotion())
                    .setVoltage(e.getVoltage())
                    .build();
            case SwitchSensorEvent e -> SwitchSensorAvro.newBuilder()
                    .setState(e.getState())
                    .build();
            case TemperatureSensorEvent e -> TemperatureSensorAvro.newBuilder()
                    .setTemperatureC(e.getTemperatureC())
                    .setTemperatureF(e.getTemperatureF())
                    .build();
            default -> throw new IllegalStateException("Неизвестный тип события датчика: " + event.getType());
        };
    }
}
