package com.csci4050.csci_cinemas.model.data.constraint;

import com.csci4050.csci_cinemas.model.data.embeddable.TimeRange;
import jakarta.validation.Constraint;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates whether the {@link TimeRange}'s {@code start} and {@code end} times are chronological.
 */
@Constraint(validatedBy = TimeRangeValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ValidTimeRange {
    String message() default "Time range must be non-null and chronological";

    Class<?>[] groups() default {};

    Class<? extends jakarta.validation.Payload>[] payload() default {};
}
