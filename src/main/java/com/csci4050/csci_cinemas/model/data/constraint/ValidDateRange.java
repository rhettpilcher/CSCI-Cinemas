package com.csci4050.csci_cinemas.model.data.constraint;

import com.csci4050.csci_cinemas.model.data.embeddable.DateRange;
import jakarta.validation.Constraint;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates whether the {@link DateRange}'s {@code start} and {@code end} dates are chronological.
 */
@Constraint(validatedBy = DateRangeValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ValidDateRange {
    String message() default "Date range must be non-null and chronological";

    Class<?>[] groups() default {};

    Class<? extends jakarta.validation.Payload>[] payload() default {};
}
