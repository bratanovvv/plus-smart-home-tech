package ru.yandex.practicum.collector.common.kafka;

import org.apache.avro.Schema;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.kafka.telemetry.event.ActionTypeAvro;
import ru.yandex.practicum.kafka.telemetry.event.ClimateSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.ConditionOperationAvro;
import ru.yandex.practicum.kafka.telemetry.event.ConditionTypeAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceActionAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceAddedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceRemovedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceTypeAvro;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.LightSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.MotionSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioAddedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioConditionAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioRemovedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.SwitchSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.TemperatureSensorAvro;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class AvroSchemaContractTest {

    private static final String NAMESPACE = "ru.yandex.practicum.kafka.telemetry.event.";

    private static List<String> fieldSignatures(Schema schema) {
        return schema.getFields().stream()
                .map(field -> field.name() + "=" + describe(field.schema()))
                .toList();
    }

    private static String describe(Schema schema) {
        return switch (schema.getType()) {
            case UNION -> schema.getTypes().stream()
                    .map(AvroSchemaContractTest::describe)
                    .toList().toString();
            case ARRAY -> "array<" + describe(schema.getElementType()) + ">";
            case ENUM, RECORD -> schema.getType().name().toLowerCase(Locale.ROOT) + ":" + schema.getFullName();
            default -> {
                String name = schema.getType().name().toLowerCase(Locale.ROOT);
                yield schema.getLogicalType() != null
                        ? name + "(" + schema.getLogicalType().getName() + ")"
                        : name;
            }
        };
    }

    @Test
    void sensorEventRootSchemaShouldMatchWireContract() {
        assertThat(fieldSignatures(SensorEventAvro.getClassSchema()))
                .containsExactly(
                        "id=string",
                        "hubId=string",
                        "timestamp=long(timestamp-millis)",
                        "payload=[" + "record:" + NAMESPACE + "ClimateSensorAvro, "
                                + "record:" + NAMESPACE + "LightSensorAvro, "
                                + "record:" + NAMESPACE + "MotionSensorAvro, "
                                + "record:" + NAMESPACE + "SwitchSensorAvro, "
                                + "record:" + NAMESPACE + "TemperatureSensorAvro]");
    }

    @Test
    void hubEventRootSchemaShouldMatchWireContract() {
        assertThat(fieldSignatures(HubEventAvro.getClassSchema()))
                .containsExactly(
                        "hub_id=string",
                        "timestamp=long(timestamp-millis)",
                        "payload=[" + "record:" + NAMESPACE + "DeviceAddedEventAvro, "
                                + "record:" + NAMESPACE + "DeviceRemovedEventAvro, "
                                + "record:" + NAMESPACE + "ScenarioAddedEventAvro, "
                                + "record:" + NAMESPACE + "ScenarioRemovedEventAvro]");
    }

    @Test
    void sensorPayloadRecordsShouldMatchWireContract() {
        assertThat(fieldSignatures(ClimateSensorAvro.getClassSchema()))
                .containsExactly("temperature_c=int", "humidity=int", "co2_level=int");
        assertThat(fieldSignatures(LightSensorAvro.getClassSchema()))
                .containsExactly("link_quality=int", "luminosity=int");
        assertThat(fieldSignatures(MotionSensorAvro.getClassSchema()))
                .containsExactly("link_quality=int", "motion=boolean", "voltage=int");
        assertThat(fieldSignatures(SwitchSensorAvro.getClassSchema()))
                .containsExactly("state=boolean");
        assertThat(fieldSignatures(TemperatureSensorAvro.getClassSchema()))
                .containsExactly("temperature_c=int", "temperature_f=int");
    }

    @Test
    void hubPayloadRecordsShouldMatchWireContract() {
        assertThat(fieldSignatures(DeviceAddedEventAvro.getClassSchema()))
                .containsExactly("id=string", "type=enum:" + NAMESPACE + "DeviceTypeAvro");
        assertThat(fieldSignatures(DeviceRemovedEventAvro.getClassSchema()))
                .containsExactly("id=string");
        assertThat(fieldSignatures(ScenarioConditionAvro.getClassSchema()))
                .containsExactly(
                        "sensor_id=string",
                        "type=enum:" + NAMESPACE + "ConditionTypeAvro",
                        "operation=enum:" + NAMESPACE + "ConditionOperationAvro",
                        "value=[null, int, boolean]");
        assertThat(fieldSignatures(DeviceActionAvro.getClassSchema()))
                .containsExactly(
                        "sensor_id=string",
                        "type=enum:" + NAMESPACE + "ActionTypeAvro",
                        "value=[null, int]");
        assertThat(fieldSignatures(ScenarioAddedEventAvro.getClassSchema()))
                .containsExactly(
                        "name=string",
                        "conditions=array<record:" + NAMESPACE + "ScenarioConditionAvro>",
                        "actions=array<record:" + NAMESPACE + "DeviceActionAvro>");
        assertThat(fieldSignatures(ScenarioRemovedEventAvro.getClassSchema()))
                .containsExactly("name=string");
    }

    @Test
    void enumsShouldMatchReferenceSymbolOrder() {
        assertThat(DeviceTypeAvro.values()).extracting(Enum::name)
                .containsExactly("MOTION_SENSOR", "TEMPERATURE_SENSOR", "LIGHT_SENSOR",
                        "CLIMATE_SENSOR", "SWITCH_SENSOR");

        assertThat(ConditionTypeAvro.values()).extracting(Enum::name)
                .containsExactly("MOTION", "LUMINOSITY", "SWITCH", "TEMPERATURE", "CO2LEVEL", "HUMIDITY");

        assertThat(ConditionOperationAvro.values()).extracting(Enum::name)
                .containsExactly("EQUALS", "GREATER_THAN", "LOWER_THAN");

        assertThat(ActionTypeAvro.values()).extracting(Enum::name)
                .containsExactly("ACTIVATE", "DEACTIVATE", "INVERSE", "SET_VALUE");
    }
}
