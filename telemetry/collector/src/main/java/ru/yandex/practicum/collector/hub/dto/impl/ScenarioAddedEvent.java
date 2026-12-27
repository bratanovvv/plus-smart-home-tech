package ru.yandex.practicum.collector.hub.dto.impl;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import ru.yandex.practicum.collector.hub.dto.HubEvent;
import ru.yandex.practicum.collector.hub.dto.HubEventType;
import ru.yandex.practicum.collector.scenario.dto.DeviceAction;
import ru.yandex.practicum.collector.scenario.dto.ScenarioCondition;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString(callSuper = true)
public class ScenarioAddedEvent extends HubEvent {

    @NotBlank
    @Size(min = 3)
    private String name;

    @NotEmpty
    @Valid
    private List<ScenarioCondition> conditions = new ArrayList<>();

    @NotEmpty
    @Valid
    private List<DeviceAction> actions = new ArrayList<>();

    @Override
    public HubEventType getType() {
        return HubEventType.SCENARIO_ADDED;
    }
}
