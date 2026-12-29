package ru.yandex.practicum.collector.sensor.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import ru.yandex.practicum.collector.common.dto.DeviceEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.ClimateSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.LightSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.MotionSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.SwitchSensorEvent;
import ru.yandex.practicum.collector.sensor.dto.impl.TemperatureSensorEvent;

/**
 * Базовый класс событий датчиков.
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = ClimateSensorEvent.class, name = "CLIMATE_SENSOR_EVENT"),
        @JsonSubTypes.Type(value = LightSensorEvent.class, name = "LIGHT_SENSOR_EVENT"),
        @JsonSubTypes.Type(value = MotionSensorEvent.class, name = "MOTION_SENSOR_EVENT"),
        @JsonSubTypes.Type(value = SwitchSensorEvent.class, name = "SWITCH_SENSOR_EVENT"),
        @JsonSubTypes.Type(value = TemperatureSensorEvent.class, name = "TEMPERATURE_SENSOR_EVENT")
})
@Getter
@Setter
@ToString(callSuper = true)
public abstract class SensorEvent extends DeviceEvent {

    @NotBlank
    private String id;

    public abstract SensorEventType getType();
}
