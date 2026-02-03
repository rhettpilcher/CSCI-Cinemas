package com.csci4050.csci_cinemas.model.data.constraint;

import com.csci4050.csci_cinemas.model.data.embeddable.DateRange;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Handles {@link DateRange} entity validation.
 */
public class DateRangeValidator implements ConstraintValidator<ValidDateRange, DateRange> {

    @Override
    public boolean isValid(DateRange dateRange,
        ConstraintValidatorContext constraintValidatorContext) {
        if (dateRange == null || dateRange.getStart() == null || dateRange.getEnd() == null) {
            return true;
        }

        return dateRange.getStart().isBefore(dateRange.getEnd())
            || dateRange.getStart().equals(dateRange.getEnd());
    }
}

