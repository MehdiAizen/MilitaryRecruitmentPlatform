
package com.example.militaryrecruitmentplatform.unit.dto;

import com.example.militaryrecruitmentplatform.dto.LoginDTO;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginDTOTest {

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
    void shouldAcceptValidLogin() {
        LoginDTO dto = new LoginDTO("user@example.com", "password123");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankEmail() {
        LoginDTO dto = new LoginDTO("", "password123");

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectInvalidEmail() {
        LoginDTO dto = new LoginDTO("invalid-email", "password123");

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankPassword() {
        LoginDTO dto = new LoginDTO("user@example.com", " ");

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldGetAndSetFields() {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("user@example.com");
        dto.setPassword("password123");

        assertEquals("user@example.com", dto.getEmail());
        assertEquals("password123", dto.getPassword());
    }
}
