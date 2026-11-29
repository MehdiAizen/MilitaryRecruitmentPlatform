
package com.example.militaryrecruitmentplatform.unit.validation;
import com.example.militaryrecruitmentplatform.validation.AgeValidator;
import com.example.militaryrecruitmentplatform.validation.ValidAge;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class AgeValidatorTest {

    private AgeValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new AgeValidator();
        context = mock(ConstraintValidatorContext.class);

        ValidAge annotation = mock(ValidAge.class);
        org.mockito.Mockito.when(annotation.min()).thenReturn(18);
        org.mockito.Mockito.when(annotation.max()).thenReturn(35);

        validator.initialize(annotation);
    }

    @Test
    void shouldAcceptMinimumAge() {
        LocalDate birthDate = LocalDate.now().minusYears(18);

        assertTrue(validator.isValid(birthDate, context));
    }

    @Test
    void shouldAcceptMaximumAge() {
        LocalDate birthDate = LocalDate.now().minusYears(35);

        assertTrue(validator.isValid(birthDate, context));
    }

    @Test
    void shouldRejectAgeBelowMinimum() {
        LocalDate birthDate = LocalDate.now().minusYears(17);

        assertFalse(validator.isValid(birthDate, context));
    }

    @Test
    void shouldRejectAgeAboveMaximum() {
        LocalDate birthDate = LocalDate.now().minusYears(36);

        assertFalse(validator.isValid(birthDate, context));
    }

    @Test
    void shouldRejectNullBirthDate() {
        assertFalse(validator.isValid(null, context));
    }
}
