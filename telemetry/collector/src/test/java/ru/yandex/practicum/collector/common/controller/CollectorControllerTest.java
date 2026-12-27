package ru.yandex.practicum.collector.common.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.collector.CollectorController;
import ru.yandex.practicum.collector.common.exception.EventPublishingException;
import ru.yandex.practicum.collector.hub.HubEventService;
import ru.yandex.practicum.collector.hub.dto.HubEvent;
import ru.yandex.practicum.collector.sensor.SensorEventService;

import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CollectorController.class)
class CollectorControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private SensorEventService sensorEventService;

    @MockBean
    private HubEventService hubEventService;

    @Test
    void shouldAcceptValidSensorEvent() throws Exception {
        mvc.perform(post("/events/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"sensor.switch.4356","hubId":"hub-1","type":"SWITCH_SENSOR_EVENT","state":true}
                                """))
                .andExpect(status().isOk());

        verify(sensorEventService).collect(any());
    }

    @Test
    void shouldAcceptValidScenarioEvent() throws Exception {
        mvc.perform(post("/events/hubs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hubId":"hub-1","type":"SCENARIO_ADDED","name":"Автосвет",
                                 "conditions":[{"sensorId":"s1","type":"MOTION","operation":"EQUALS","value":1}],
                                 "actions":[{"sensorId":"s2","type":"ACTIVATE"}]}
                                """))
                .andExpect(status().isOk());

        verify(hubEventService).collect(any(HubEvent.class));
    }

    @Test
    void shouldReturnUnifiedBodyOnValidationFailure() throws Exception {
        mvc.perform(post("/events/hubs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hubId":"hub-1","type":"SCENARIO_ADDED","name":"ab",
                                 "conditions":[{"sensorId":"s1","type":"MOTION","operation":"EQUALS","value":1}],
                                 "actions":[{"sensorId":"s2","type":"ACTIVATE"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Запрос не прошёл валидацию"))
                .andExpect(jsonPath("$.path").value("/events/hubs"))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[0].field").value("name"));
    }

    @Test
    void shouldReturn400OnUnknownType() throws Exception {
        mvc.perform(post("/events/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"s","hubId":"h","type":"UNKNOWN"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Некорректное тело запроса"))
                .andExpect(jsonPath("$.path").value("/events/sensors"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void shouldReturn400OnMalformedJson() throws Exception {
        mvc.perform(post("/events/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hubId\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Некорректное тело запроса"))
                .andExpect(jsonPath("$.path").value("/events/sensors"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void shouldReturn405WithUnifiedBodyOnWrongMethod() throws Exception {
        mvc.perform(get("/events/sensors"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.error").value("Method Not Allowed"))
                .andExpect(jsonPath("$.message").value("Запрос отклонён"))
                .andExpect(jsonPath("$.path").value("/events/sensors"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void shouldReturn415WithUnifiedBodyOnUnsupportedContentType() throws Exception {
        mvc.perform(post("/events/sensors")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("{}"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.error").value("Unsupported Media Type"))
                .andExpect(jsonPath("$.message").value("Запрос отклонён"))
                .andExpect(jsonPath("$.path").value("/events/sensors"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void shouldReturn404WithUnifiedBodyOnUnknownPath() throws Exception {
        mvc.perform(get("/events/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Запрос отклонён"))
                .andExpect(jsonPath("$.path").value("/events/unknown"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @ParameterizedTest
    @MethodSource("missingRequiredSensorFields")
    void shouldReturn400WhenRequiredSensorFieldIsMissing(String json, String field) throws Exception {
        mvc.perform(post("/events/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Запрос не прошёл валидацию"))
                .andExpect(jsonPath("$.path").value("/events/sensors"))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[0].field").value(field));
    }

    private static Stream<Arguments> missingRequiredSensorFields() {
        return Stream.of(
                Arguments.of("""
                        {"id":"s","hubId":"h","type":"CLIMATE_SENSOR_EVENT","humidity":40,"co2Level":600}
                        """, "temperatureC"),
                Arguments.of("""
                        {"id":"s","hubId":"h","type":"CLIMATE_SENSOR_EVENT","temperatureC":22,"co2Level":600}
                        """, "humidity"),
                Arguments.of("""
                        {"id":"s","hubId":"h","type":"CLIMATE_SENSOR_EVENT","temperatureC":22,"humidity":40}
                        """, "co2Level"),
                Arguments.of("""
                        {"id":"s","hubId":"h","type":"MOTION_SENSOR_EVENT","motion":true,"voltage":3000}
                        """, "linkQuality"),
                Arguments.of("""
                        {"id":"s","hubId":"h","type":"MOTION_SENSOR_EVENT","linkQuality":80,"voltage":3000}
                        """, "motion"),
                Arguments.of("""
                        {"id":"s","hubId":"h","type":"MOTION_SENSOR_EVENT","linkQuality":80,"motion":true}
                        """, "voltage"),
                Arguments.of("""
                        {"id":"s","hubId":"h","type":"SWITCH_SENSOR_EVENT"}
                        """, "state"),
                Arguments.of("""
                        {"id":"s","hubId":"h","type":"TEMPERATURE_SENSOR_EVENT","temperatureF":70}
                        """, "temperatureC"),
                Arguments.of("""
                        {"id":"s","hubId":"h","type":"TEMPERATURE_SENSOR_EVENT","temperatureC":21}
                        """, "temperatureF"),
                Arguments.of("""
                        {"id":"s","hubId":"h","type":"LIGHT_SENSOR_EVENT","luminosity":59}
                        """, "linkQuality"),
                Arguments.of("""
                        {"id":"s","hubId":"h","type":"LIGHT_SENSOR_EVENT","linkQuality":80}
                        """, "luminosity")
        );
    }

    @Test
    void shouldReturn400WhenConditionValueHasUnsupportedType() throws Exception {
        mvc.perform(post("/events/hubs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hubId":"hub-1","type":"SCENARIO_ADDED","name":"Автосвет",
                                 "conditions":[{"sensorId":"s1","type":"MOTION","operation":"EQUALS","value":"oops"}],
                                 "actions":[{"sensorId":"s2","type":"ACTIVATE"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("conditions[0].value"));
    }

    @Test
    void shouldReturn400WhenConditionValueIsFractional() throws Exception {
        mvc.perform(post("/events/hubs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hubId":"hub-1","type":"SCENARIO_ADDED","name":"Автосвет",
                                 "conditions":[{"sensorId":"s1","type":"MOTION","operation":"EQUALS","value":1.5}],
                                 "actions":[{"sensorId":"s2","type":"ACTIVATE"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("conditions[0].value"));
    }

    @Test
    void shouldReturn400WhenActionValueIsFractional() throws Exception {
        mvc.perform(post("/events/hubs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hubId":"hub-1","type":"SCENARIO_ADDED","name":"Автосвет",
                                 "conditions":[{"sensorId":"s1","type":"MOTION","operation":"EQUALS","value":1}],
                                 "actions":[{"sensorId":"s2","type":"SET_VALUE","value":1.5}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Некорректное тело запроса"));
    }

    @Test
    void shouldReturn400WhenActionValueIsString() throws Exception {
        mvc.perform(post("/events/hubs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hubId":"hub-1","type":"SCENARIO_ADDED","name":"Автосвет",
                                 "conditions":[{"sensorId":"s1","type":"MOTION","operation":"EQUALS","value":1}],
                                 "actions":[{"sensorId":"s2","type":"SET_VALUE","value":"oops"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Некорректное тело запроса"));
    }

    @Test
    void shouldReturnUnifiedBodyOnUnexpectedError() throws Exception {
        doThrow(new IllegalStateException("сбой"))
                .when(sensorEventService).collect(any());

        mvc.perform(post("/events/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"s","hubId":"h","type":"SWITCH_SENSOR_EVENT","state":true}
                                """))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Внутренняя ошибка сервера"))
                .andExpect(jsonPath("$.path").value("/events/sensors"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void shouldReturnUnifiedBodyWhenKafkaPublishFails() throws Exception {
        doThrow(new EventPublishingException("Kafka недоступна", null))
                .when(hubEventService).collect(any(HubEvent.class));

        mvc.perform(post("/events/hubs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hubId":"hub-1","type":"DEVICE_REMOVED","id":"sensor.light.3"}
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.error").value("Service Unavailable"))
                .andExpect(jsonPath("$.message").value("Kafka недоступна, событие не сохранено"))
                .andExpect(jsonPath("$.path").value("/events/hubs"))
                .andExpect(jsonPath("$.errors").isArray());
    }
}
