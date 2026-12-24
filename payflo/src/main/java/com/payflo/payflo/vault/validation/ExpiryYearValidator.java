package com.payflo.payflo.vault.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Year;

public class ExpiryYearValidator implements ConstraintValidator<ExpiryYear, Integer> {
    @Override
    public boolean isValid(Integer inputYear, ConstraintValidatorContext context) {
        int currentYear = Year.now().getValue();
        return inputYear != null && inputYear >= currentYear;
    }
}
