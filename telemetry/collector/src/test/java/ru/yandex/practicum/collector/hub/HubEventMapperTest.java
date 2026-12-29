package ru.yandex.practicum.collector.hub;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.collector.hub.dto.impl.DeviceAddedEvent;
import ru.yandex.practicum.collector.hub.dto.impl.DeviceRemovedEvent;
import ru.yandex.practicum.collector.hub.dto.DeviceType;
import ru.yandex.practicum.collector.hub.dto.impl.ScenarioAddedEvent;
import ru.yandex.practicum.collector.hub.dto.impl.ScenarioRemovedEvent;
import ru.yandex.practicum.collector.scenario.dto.ActionType;
import ru.yandex.practicum.collector.scenario.dto.ConditionOperation;
import ru.yandex.practicum.collector.scenario.dto.ConditionType;
import ru.yandex.practicum.collector.scenario.dto.DeviceAction;
import ru.yandex.practicum.collector.scenario.dto.ScenarioCondition;
import ru.yandex.practicum.kafka.telemetry.event.DeviceAddedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceRemovedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceTypeAvro;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioAddedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioRemovedEventAvro;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class HubEventMapperTest {

    private final HubEventMapper mapper = new HubEventMapper();

    private static final Instant TIMESTAMP = Instant.parse("2024-08-06T15:11:24.157Z");

    @Test
    void shouldMapDeviceAddedEvent() {
        DeviceAddedEvent event = new DeviceAddedEvent();
        event.setHubId("hub-1");
        event.setTimestamp(TIMESTAMP);
        event.setId("sensor.light.3");
        event.setDeviceType(DeviceType.MOTION_SENSOR);

        HubEventAvro avro = mapper.map(event);

        assertThat(avro.getHubId()).isEqualTo("hub-1");
        assertThat(avro.getTimestamp()).isEqualTo(TIMESTAMP);
        assertThat(avro.getPayload()).isInstanceOf(DeviceAddedEventAvro.class);
        DeviceAddedEventAvro payload = (DeviceAddedEventAvro) avro.getPayload();
        assertThat(payload.getId()).isEqualTo("sensor.light.3");
        assertThat(payload.getType()).isEqualTo(DeviceTypeAvro.MOTION_SENSOR);
    }

    @Test
    void shouldMapDeviceRemovedEvent() {
        DeviceRemovedEvent event = new DeviceRemovedEvent();
        event.setHubId("hub-1");
        event.setTimestamp(TIMESTAMP);
        event.setId("sensor.light.3");

        HubEventAvro avro = mapper.map(event);

        assertThat(avro.getPayload()).isInstanceOf(DeviceRemovedEventAvro.class);
        assertThat(((DeviceRemovedEventAvro) avro.getPayload()).getId()).isEqualTo("sensor.light.3");
    }

    @Test
    void shouldMapScenarioAddedEvent() {
        ScenarioCondition motion = new ScenarioCondition();
        motion.setSensorId("s1");
        motion.setType(ConditionType.MOTION);
        motion.setOperation(ConditionOperation.EQUALS);
        motion.setValue(1);

        ScenarioCondition switchCondition = new ScenarioCondition();
        switchCondition.setSensorId("s2");
        switchCondition.setType(ConditionType.SWITCH);
        switchCondition.setOperation(ConditionOperation.EQUALS);
        switchCondition.setValue(true);

        ScenarioCondition withoutValue = new ScenarioCondition();
        withoutValue.setSensorId("s3");
        withoutValue.setType(ConditionType.LUMINOSITY);
        withoutValue.setOperation(ConditionOperation.LOWER_THAN);

        DeviceAction activate = new DeviceAction();
        activate.setSensorId("s4");
        activate.setType(ActionType.ACTIVATE);

        DeviceAction setValue = new DeviceAction();
        setValue.setSensorId("s5");
        setValue.setType(ActionType.SET_VALUE);
        setValue.setValue(40);

        ScenarioAddedEvent event = new ScenarioAddedEvent();
        event.setHubId("hub-1");
        event.setTimestamp(TIMESTAMP);
        event.setName("Автосвет (коридор)");
        event.setConditions(List.of(motion, switchCondition, withoutValue));
        event.setActions(List.of(activate, setValue));

        HubEventAvro avro = mapper.map(event);

        assertThat(avro.getPayload()).isInstanceOf(ScenarioAddedEventAvro.class);
        ScenarioAddedEventAvro payload = (ScenarioAddedEventAvro) avro.getPayload();
        assertThat(payload.getName()).isEqualTo("Автосвет (коридор)");
        assertThat(payload.getConditions()).hasSize(3);
        assertThat(payload.getConditions().get(0).getValue()).isEqualTo(1);
        assertThat(payload.getConditions().get(1).getValue()).isEqualTo(true);
        assertThat(payload.getConditions().get(2).getValue()).isNull();
        assertThat(payload.getActions()).hasSize(2);
        assertThat(payload.getActions().get(0).getValue()).isNull();
        assertThat(payload.getActions().get(1).getValue()).isEqualTo(40);
    }

    @Test
    void shouldMapScenarioRemovedEvent() {
        ScenarioRemovedEvent event = new ScenarioRemovedEvent();
        event.setHubId("hub-1");
        event.setTimestamp(TIMESTAMP);
        event.setName("Автосвет (коридор)");

        HubEventAvro avro = mapper.map(event);

        assertThat(avro.getPayload()).isInstanceOf(ScenarioRemovedEventAvro.class);
        assertThat(((ScenarioRemovedEventAvro) avro.getPayload()).getName()).isEqualTo("Автосвет (коридор)");
    }

    @Test
    void shouldFallbackToNowWhenTimestampMissing() {
        DeviceRemovedEvent event = new DeviceRemovedEvent();
        event.setHubId("h");
        event.setTimestamp(null);
        event.setId("s");

        HubEventAvro avro = mapper.map(event);

        assertThat(avro.getTimestamp()).isNotNull().isBeforeOrEqualTo(Instant.now());
    }
}
