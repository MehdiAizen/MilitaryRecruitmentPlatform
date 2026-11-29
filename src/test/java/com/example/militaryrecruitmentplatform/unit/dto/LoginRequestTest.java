
package com.example.militaryrecruitmentplatform.unit.dto;

import com.example.militaryrecruitmentplatform.dto.LoginRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginRequestTest {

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
    void shouldAcceptValidLoginRequest() {
        LoginRequest request = LoginRequest.builder()
                .email("user@example.com")
                .password("secret123")
                .build();

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankEmail() {
        LoginRequest request = LoginRequest.builder()
                .email("")
                .password("secret123")
                .build();

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectInvalidEmail() {
        LoginRequest request = LoginRequest.builder()
                .email("invalid-email")
                .password("secret123")
                .build();

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankPassword() {
        LoginRequest request = LoginRequest.builder()
                .email("user@example.com")
                .password(" ")
                .build();

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectPasswordShorterThanSixCharacters() {
        LoginRequest request = LoginRequest.builder()
                .email("user@example.com")
                .password("abc12")
                .build();

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldAcceptPasswordWithExactlySixCharacters() {
        LoginRequest request = LoginRequest.builder()
                .email("user@example.com")
                .password("abc123")
                .build();

        assertTrue(validator.validate(request).isEmpty());
    }
}
