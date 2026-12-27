package ru.yandex.practicum.collector.hub.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.collector.hub.dto.impl.DeviceAddedEvent;
import ru.yandex.practicum.collector.hub.dto.impl.DeviceRemovedEvent;
import ru.yandex.practicum.collector.hub.dto.impl.ScenarioAddedEvent;
import ru.yandex.practicum.collector.hub.dto.impl.ScenarioRemovedEvent;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HubEventJsonTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void shouldDeserializeDeviceAddedEvent() throws Exception {
        String json = """
                {"hubId":"hub.12345","timestamp":"2024-08-06T15:11:24.157Z",
                 "type":"DEVICE_ADDED","id":"sensor.light.3","deviceType":"MOTION_SENSOR"}
                """;

        HubEvent event = objectMapper.readValue(json, HubEvent.class);

        assertThat(event).isInstanceOf(DeviceAddedEvent.class);
        DeviceAddedEvent added = (DeviceAddedEvent) event;
        assertThat(added.getHubId()).isEqualTo("hub.12345");
        assertThat(added.getTimestamp()).isEqualTo(Instant.parse("2024-08-06T15:11:24.157Z"));
        assertThat(added.getId()).isEqualTo("sensor.light.3");
        assertThat(added.getDeviceType()).isEqualTo(DeviceType.MOTION_SENSOR);
        assertThat(added.getType()).isEqualTo(HubEventType.DEVICE_ADDED);
    }

    @Test
    void shouldDeserializeDeviceRemovedEvent() throws Exception {
        String json = """
                {"hubId":"hub.12345","timestamp":"2024-08-06T15:11:24.157Z",
                 "type":"DEVICE_REMOVED","id":"sensor.light.3"}
                """;

        HubEvent event = objectMapper.readValue(json, HubEvent.class);

        assertThat(event).isInstanceOf(DeviceRemovedEvent.class);
        assertThat(((DeviceRemovedEvent) event).getId()).isEqualTo("sensor.light.3");
    }

    @Test
    void shouldDeserializeScenarioAddedEvent() throws Exception {
        String json = """
                {"hubId":"hub-1","timestamp":"2024-08-06T15:11:24.157Z","type":"SCENARIO_ADDED",
                 "name":"Автосвет (коридор)",
                 "conditions":[
                    {"sensorId":"s1","type":"MOTION","operation":"EQUALS","value":1},
                    {"sensorId":"s2","type":"SWITCH","operation":"EQUALS","value":true},
                    {"sensorId":"s3","type":"LUMINOSITY","operation":"LOWER_THAN"}
                 ],
                 "actions":[
                    {"sensorId":"s4","type":"ACTIVATE"},
                    {"sensorId":"s5","type":"SET_VALUE","value":40}
                 ]}
                """;

        HubEvent event = objectMapper.readValue(json, HubEvent.class);

        assertThat(event).isInstanceOf(ScenarioAddedEvent.class);
        ScenarioAddedEvent scenario = (ScenarioAddedEvent) event;
        assertThat(scenario.getName()).isEqualTo("Автосвет (коридор)");
        assertThat(scenario.getConditions()).hasSize(3);
        assertThat(scenario.getConditions().get(0).getValue()).isEqualTo(1);
        assertThat(scenario.getConditions().get(1).getValue()).isEqualTo(true);
        assertThat(scenario.getConditions().get(2).getValue()).isNull();
        assertThat(scenario.getActions()).hasSize(2);
        assertThat(scenario.getActions().get(0).getValue()).isNull();
        assertThat(scenario.getActions().get(1).getValue()).isEqualTo(40);
    }

    @Test
    void shouldDeserializeScenarioRemovedEvent() throws Exception {
        String json = """
                {"hubId":"hub-1","timestamp":"2024-08-06T15:11:24.157Z",
                 "type":"SCENARIO_REMOVED","name":"Автосвет (коридор)"}
                """;

        HubEvent event = objectMapper.readValue(json, HubEvent.class);

        assertThat(event).isInstanceOf(ScenarioRemovedEvent.class);
        assertThat(((ScenarioRemovedEvent) event).getName()).isEqualTo("Автосвет (коридор)");
    }

    @Test
    void shouldLeaveTimestampNullWhenAbsent() throws Exception {
        String json = """
                {"hubId":"h","type":"DEVICE_REMOVED","id":"s"}
                """;

        HubEvent event = objectMapper.readValue(json, HubEvent.class);

        // дефолтное время подставляет HubEventMapper (см. HubEventMapperTest)
        assertThat(event.getTimestamp()).isNull();
    }

    @Test
    void shouldRejectUnknownType() {
        String json = """
                {"hubId":"h","type":"UNKNOWN"}
                """;

        assertThatThrownBy(() -> objectMapper.readValue(json, HubEvent.class))
                .isInstanceOf(com.fasterxml.jackson.databind.exc.InvalidTypeIdException.class);
    }
}
