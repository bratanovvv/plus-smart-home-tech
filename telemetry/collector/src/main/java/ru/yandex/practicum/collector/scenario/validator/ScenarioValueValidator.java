package ru.yandex.practicum.collector.scenario.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ScenarioValueValidator implements ConstraintValidator<ScenarioValue, Object> {

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        return value == null || value instanceof Integer || value instanceof Boolean;
    }
}
