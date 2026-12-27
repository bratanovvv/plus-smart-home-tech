package ru.yandex.practicum.collector.common.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CollectorPropertiesValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldRejectBlankBootstrapServers() {
        CollectorKafkaProperties properties = new CollectorKafkaProperties(" ");

        Set<ConstraintViolation<CollectorKafkaProperties>> violations = validator.validate(properties);

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString())
                .isEqualTo("bootstrapServers");
    }

    @Test
    void shouldRejectBlankTopics() {
        CollectorTopicsProperties properties =
                new CollectorTopicsProperties("telemetry.sensors.v1", "");

        Set<ConstraintViolation<CollectorTopicsProperties>> violations = validator.validate(properties);

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString())
                .isEqualTo("hubsTopic");
    }
}
