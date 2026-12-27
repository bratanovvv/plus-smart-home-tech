package ru.yandex.practicum.collector.common.kafka;

import org.apache.avro.io.DecoderFactory;
import org.apache.avro.specific.SpecificDatumReader;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.kafka.serializer.GeneralAvroSerializer;
import ru.yandex.practicum.kafka.telemetry.event.ActionTypeAvro;
import ru.yandex.practicum.kafka.telemetry.event.ConditionOperationAvro;
import ru.yandex.practicum.kafka.telemetry.event.ConditionTypeAvro;
import ru.yandex.practicum.kafka.telemetry.event.DeviceActionAvro;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.MotionSensorAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioAddedEventAvro;
import ru.yandex.practicum.kafka.telemetry.event.ScenarioConditionAvro;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GeneralAvroSerializerTest {

    private final GeneralAvroSerializer serializer = new GeneralAvroSerializer();

    @Test
    void shouldRoundtripSensorEvent() throws Exception {
        SensorEventAvro original = SensorEventAvro.newBuilder()
                .setId("sensor.motion.1")
                .setHubId("hub-1")
                .setTimestamp(Instant.parse("2024-08-06T15:11:24.157Z"))
                .setPayload(MotionSensorAvro.newBuilder()
                        .setLinkQuality(80)
                        .setMotion(true)
                        .setVoltage(3000)
                        .build())
                .build();

        byte[] bytes = serializer.serialize("telemetry.sensors.v1", original);

        SensorEventAvro decoded = new SpecificDatumReader<SensorEventAvro>(SensorEventAvro.getClassSchema())
                .read(null, DecoderFactory.get().binaryDecoder(bytes, null));

        assertEquals(original, decoded);
    }

    @Test
    void shouldRoundtripHubEventWithScenario() throws Exception {
        HubEventAvro original = HubEventAvro.newBuilder()
                .setHubId("hub-1")
                .setTimestamp(Instant.parse("2024-08-06T15:11:24.157Z"))
                .setPayload(ScenarioAddedEventAvro.newBuilder()
                        .setName("Автосвет (коридор)")
                        .setConditions(List.of(
                                ScenarioConditionAvro.newBuilder()
                                        .setSensorId("s1")
                                        .setType(ConditionTypeAvro.MOTION)
                                        .setOperation(ConditionOperationAvro.EQUALS)
                                        .setValue(true)
                                        .build(),
                                ScenarioConditionAvro.newBuilder()
                                        .setSensorId("s2")
                                        .setType(ConditionTypeAvro.LUMINOSITY)
                                        .setOperation(ConditionOperationAvro.LOWER_THAN)
                                        .build()))
                        .setActions(List.of(
                                DeviceActionAvro.newBuilder()
                                        .setSensorId("s3")
                                        .setType(ActionTypeAvro.SET_VALUE)
                                        .setValue(40)
                                        .build(),
                                DeviceActionAvro.newBuilder()
                                        .setSensorId("s4")
                                        .setType(ActionTypeAvro.DEACTIVATE)
                                        .build()))
                        .build())
                .build();

        byte[] bytes = serializer.serialize("telemetry.hubs.v1", original);

        HubEventAvro decoded = new SpecificDatumReader<HubEventAvro>(HubEventAvro.getClassSchema())
                .read(null, DecoderFactory.get().binaryDecoder(bytes, null));

        assertEquals(original, decoded);
    }

    @Test
    void shouldReturnNullForNullData() {
        assertNull(serializer.serialize("telemetry.sensors.v1", null));
    }

    @Test
    void shouldSerializeConcurrentlyWithoutDataRace() throws Exception {
        SensorEventAvro original = SensorEventAvro.newBuilder()
                .setId("sensor.motion.1")
                .setHubId("hub-1")
                .setTimestamp(Instant.parse("2024-08-06T15:11:24.157Z"))
                .setPayload(MotionSensorAvro.newBuilder()
                        .setLinkQuality(80)
                        .setMotion(true)
                        .setVoltage(3000)
                        .build())
                .build();
        byte[] expected = serializer.serialize("telemetry.sensors.v1", original);

        ExecutorService executor = Executors.newFixedThreadPool(4);
        try {
            List<Future<byte[]>> futures = new ArrayList<>();
            for (int i = 0; i < 16; i++) {
                futures.add(executor.submit(() -> serializer.serialize("telemetry.sensors.v1", original)));
            }
            for (Future<byte[]> future : futures) {
                assertArrayEquals(expected, future.get());
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
