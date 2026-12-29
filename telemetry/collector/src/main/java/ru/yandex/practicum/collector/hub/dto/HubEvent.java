package ru.yandex.practicum.collector.hub.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import ru.yandex.practicum.collector.common.dto.DeviceEvent;
import ru.yandex.practicum.collector.hub.dto.impl.DeviceAddedEvent;
import ru.yandex.practicum.collector.hub.dto.impl.DeviceRemovedEvent;
import ru.yandex.practicum.collector.hub.dto.impl.ScenarioAddedEvent;
import ru.yandex.practicum.collector.hub.dto.impl.ScenarioRemovedEvent;

/**
 * Базовый класс событий хаба.
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = DeviceAddedEvent.class, name = "DEVICE_ADDED"),
        @JsonSubTypes.Type(value = DeviceRemovedEvent.class, name = "DEVICE_REMOVED"),
        @JsonSubTypes.Type(value = ScenarioAddedEvent.class, name = "SCENARIO_ADDED"),
        @JsonSubTypes.Type(value = ScenarioRemovedEvent.class, name = "SCENARIO_REMOVED")
})
@Getter
@Setter
@ToString(callSuper = true)
public abstract class HubEvent extends DeviceEvent {

    public abstract HubEventType getType();
}
