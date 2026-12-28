package ru.yandex.practicum.collector.common.service;

import org.apache.avro.specific.SpecificRecordBase;
import ru.yandex.practicum.collector.common.dto.DeviceEvent;
import ru.yandex.practicum.collector.common.kafka.EventProducer;
import ru.yandex.practicum.collector.common.mapper.EventMapper;

import java.time.Instant;

public abstract class AbstractEventService<E extends DeviceEvent, A extends SpecificRecordBase> {

    private final EventMapper<E, A> mapper;
    private final EventProducer producer;
    private final String topic;

    protected AbstractEventService(EventMapper<E, A> mapper,
                                   EventProducer producer,
                                   String topic) {
        this.mapper = mapper;
        this.producer = producer;
        this.topic = topic;
    }

    public void collect(E event) {
        if (event.getTimestamp() == null) {
            event.setTimestamp(Instant.now());
        }
        producer.send(topic, event.getHubId(), event.getTimestamp(), mapper.map(event));
    }
}
