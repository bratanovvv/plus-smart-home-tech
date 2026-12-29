package ru.yandex.practicum.collector.sensor;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.collector.common.config.CollectorTopicsProperties;
import ru.yandex.practicum.collector.common.kafka.EventProducer;
import ru.yandex.practicum.collector.common.service.AbstractEventService;
import ru.yandex.practicum.kafka.telemetry.event.SensorEventAvro;
import ru.yandex.practicum.collector.sensor.dto.SensorEvent;

@Service
public class SensorEventService extends AbstractEventService<SensorEvent, SensorEventAvro> {

    public SensorEventService(SensorEventMapper mapper,
                              EventProducer producer,
                              CollectorTopicsProperties topics) {
        super(mapper, producer, topics.sensorsTopic());
    }
}
