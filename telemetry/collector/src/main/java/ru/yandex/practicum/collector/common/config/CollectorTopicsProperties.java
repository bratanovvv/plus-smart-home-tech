package ru.yandex.practicum.collector.common.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "collector.kafka.topics")
public record CollectorTopicsProperties(
        @NotBlank String sensorsTopic,
        @NotBlank String hubsTopic) {
}
