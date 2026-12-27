package ru.yandex.practicum.collector.scenario.validator;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.collector.scenario.dto.ConditionOperation;
import ru.yandex.practicum.collector.scenario.dto.ConditionType;
import ru.yandex.practicum.collector.scenario.dto.ScenarioCondition;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ScenarioConditionValueTest {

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

    private static ScenarioCondition condition(Object value) {
        ScenarioCondition condition = new ScenarioCondition();
        condition.setSensorId("sensor-1");
        condition.setType(ConditionType.MOTION);
        condition.setOperation(ConditionOperation.EQUALS);
        condition.setValue(value);
        return condition;
    }

    private static boolean valueIsValid(ScenarioCondition condition) {
        return validator.validate(condition).isEmpty();
    }

    @Test
    void shouldAcceptNullIntegerAndBoolean() {
        assertThat(valueIsValid(condition(null))).isTrue();
        assertThat(valueIsValid(condition(1))).isTrue();
        assertThat(valueIsValid(condition(true))).isTrue();
    }

    @Test
    void shouldRejectOtherTypes() {
        assertThat(valueIsValid(condition("oops"))).isFalse();
        assertThat(valueIsValid(condition(1.5))).isFalse();
        // число за пределами int Jackson распознаёт как Long — тоже невалидно
        assertThat(valueIsValid(condition(Long.MAX_VALUE))).isFalse();
    }

    @Test
    void shouldReportViolationOnValueField() {
        Set<ConstraintViolation<ScenarioCondition>> violations = validator.validate(condition("oops"));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("value");
    }
}
