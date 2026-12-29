package ru.yandex.practicum.collector.scenario.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ScenarioValueValidator.class)
public @interface ScenarioValue {

    String message() default "Значение условия сценария должно быть целым числом, логическим значением или отсутствовать";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
