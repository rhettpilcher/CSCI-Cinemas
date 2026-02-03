package com.csci4050.csci_cinemas.model.data.constraint;

import com.csci4050.csci_cinemas.model.data.embeddable.TimeRange;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Handles {@link TimeRange} entity validation.
 */
public class TimeRangeValidator implements ConstraintValidator<ValidTimeRange, TimeRange> {

    @Override
    public boolean isValid(TimeRange timeRange,
        ConstraintValidatorContext constraintValidatorContext) {
        if (timeRange == null || timeRange.getStart() == null || timeRange.getEnd() == null) {
            return true;
        }

        return timeRange.getStart().isBefore(timeRange.getEnd());
    }
}
