package ru.yandex.practicum.collector.hub;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.collector.common.mapper.EventMapper;
import ru.yandex.practicum.collector.hub.dto.HubEvent;
import ru.yandex.practicum.collector.hub.dto.impl.DeviceAddedEvent;
import ru.yandex.practicum.collector.hub.dto.impl.DeviceRemovedEvent;
import ru.yandex.practicum.collector.hub.dto.impl.ScenarioAddedEvent;
import ru.yandex.practicum.collector.hub.dto.impl.ScenarioRemovedEvent;
import ru.yandex.practicum.collector.scenario.dto.DeviceAction;
import ru.yandex.practicum.collector.scenario.dto.ScenarioCondition;
import ru.yandex.practicum.kafka.telemetry.event.ActionTypeAvro;
import ru.yandex.practicum.kafka.telemetry.event.ConditionOperationAvro;
import ru.yandex.practicum.kafka.telemetry.event.ConditionTypeAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceActionAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceAddedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceRemovedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceTypeAvro;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioAddedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioConditionAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioRemovedEventAvro;

import java.time.Instant;

@Component
public class HubEventMapper implements EventMapper<HubEvent, HubEventAvro> {

    @Override
    public HubEventAvro map(HubEvent event) {
        Instant timestamp = event.getTimestamp() == null ? Instant.now() : event.getTimestamp();
        return HubEventAvro.newBuilder()
                .setHubId(event.getHubId())
                .setTimestamp(timestamp)
                .setPayload(mapPayload(event))
                .build();
    }

    private Object mapPayload(HubEvent event) {
        return switch (event) {
            case DeviceAddedEvent e -> DeviceAddedEventAvro.newBuilder()
                    .setId(e.getId())
                    .setType(DeviceTypeAvro.valueOf(e.getDeviceType().name()))
                    .build();
            case DeviceRemovedEvent e -> DeviceRemovedEventAvro.newBuilder()
                    .setId(e.getId())
                    .build();
            case ScenarioAddedEvent e -> ScenarioAddedEventAvro.newBuilder()
                    .setName(e.getName())
                    .setConditions(e.getConditions().stream().map(this::mapCondition).toList())
                    .setActions(e.getActions().stream().map(this::mapAction).toList())
                    .build();
            case ScenarioRemovedEvent e -> ScenarioRemovedEventAvro.newBuilder()
                    .setName(e.getName())
                    .build();
            default -> throw new IllegalStateException("Неизвестный тип события хаба: " + event.getType());
        };
    }

    private ScenarioConditionAvro mapCondition(ScenarioCondition condition) {
        return ScenarioConditionAvro.newBuilder()
                .setSensorId(condition.getSensorId())
                .setType(ConditionTypeAvro.valueOf(condition.getType().name()))
                .setOperation(ConditionOperationAvro.valueOf(condition.getOperation().name()))
                .setValue(condition.getValue())
                .build();
    }

    private DeviceActionAvro mapAction(DeviceAction action) {
        return DeviceActionAvro.newBuilder()
                .setSensorId(action.getSensorId())
                .setType(ActionTypeAvro.valueOf(action.getType().name()))
                .setValue(action.getValue())
                .build();
    }
}
