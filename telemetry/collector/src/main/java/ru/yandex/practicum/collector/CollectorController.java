package ru.yandex.practicum.collector;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.collector.hub.HubEventService;
import ru.yandex.practicum.collector.hub.dto.HubEvent;
import ru.yandex.practicum.collector.sensor.SensorEventService;
import ru.yandex.practicum.collector.sensor.dto.SensorEvent;

@Slf4j
@RestController
@RequestMapping("/events")
public class CollectorController {

    private final HubEventService hubEventService;
    private final SensorEventService sensorEventService;

    public CollectorController(HubEventService hubEventService,
                               SensorEventService sensorEventService) {
        this.hubEventService = hubEventService;
        this.sensorEventService = sensorEventService;
    }

    @PostMapping("/sensors")
    public void collectSensorEvent(@Valid @RequestBody SensorEvent event) {
        log.debug("Принято событие датчика: {}", event);
        sensorEventService.collect(event);
    }

    @PostMapping("/hubs")
    public void collectHubEvent(@Valid @RequestBody HubEvent event) {
        log.debug("Принято событие хаба: {}", event);
        hubEventService.collect(event);
    }
}
