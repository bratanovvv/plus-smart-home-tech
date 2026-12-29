package ru.yandex.practicum.collector.hub;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.collector.common.config.CollectorTopicsProperties;
import ru.yandex.practicum.collector.common.kafka.EventProducer;
import ru.yandex.practicum.collector.common.service.AbstractEventService;
import ru.yandex.practicum.collector.hub.dto.HubEvent;
import ru.yandex.practicum.kafka.telemetry.event.HubEventAvro;

@Service
public class HubEventService extends AbstractEventService<HubEvent, HubEventAvro> {

    public HubEventService(HubEventMapper mapper,
                           EventProducer producer,
                           CollectorTopicsProperties topics) {
        super(mapper, producer, topics.hubsTopic());
    }
}
