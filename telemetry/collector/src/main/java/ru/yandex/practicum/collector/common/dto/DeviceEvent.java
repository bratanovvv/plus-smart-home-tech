package ru.yandex.practicum.collector.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;

/**
 * Базовое DTO любого события умного дома.
 */
@Getter
@Setter
@ToString
public abstract class DeviceEvent {

    @NotBlank
    private String hubId;

    private Instant timestamp;
}
