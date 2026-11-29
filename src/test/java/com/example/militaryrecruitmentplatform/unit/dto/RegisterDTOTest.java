
package com.example.militaryrecruitmentplatform.unit.dto;

import com.example.militaryrecruitmentplatform.dto.RegisterDTO;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegisterDTOTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldAcceptValidRegistration() {
        RegisterDTO dto = RegisterDTO.builder()
                .nom("Ben Ali")
                .prenom("Ahmed")
                .email("ahmed@example.com")
                .password("secret123")
                .build();

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankNom() {
        RegisterDTO dto = new RegisterDTO(
                " ", "Ahmed", "ahmed@example.com", "secret123"
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankPrenom() {
        RegisterDTO dto = new RegisterDTO(
                "Ben Ali", " ", "ahmed@example.com", "secret123"
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankEmail() {
        RegisterDTO dto = new RegisterDTO(
                "Ben Ali", "Ahmed", " ", "secret123"
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectInvalidEmail() {
        RegisterDTO dto = new RegisterDTO(
                "Ben Ali", "Ahmed", "invalid-email", "secret123"
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankPassword() {
        RegisterDTO dto = new RegisterDTO(
                "Ben Ali", "Ahmed", "ahmed@example.com", " "
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectPasswordShorterThanSixCharacters() {
        RegisterDTO dto = new RegisterDTO(
                "Ben Ali", "Ahmed", "ahmed@example.com", "abc12"
        );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldAcceptPasswordWithExactlySixCharacters() {
        RegisterDTO dto = new RegisterDTO(
                "Ben Ali", "Ahmed", "ahmed@example.com", "abc123"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldCreateDTOUsingNoArgsConstructorAndSetters() {
        RegisterDTO dto = new RegisterDTO();
        dto.setNom("Ben Ali");
        dto.setPrenom("Ahmed");
        dto.setEmail("ahmed@example.com");
        dto.setPassword("secret123");

        assertEquals("Ben Ali", dto.getNom());
        assertEquals("Ahmed", dto.getPrenom());
        assertEquals("ahmed@example.com", dto.getEmail());
        assertEquals("secret123", dto.getPassword());
    }

    @Test
    void shouldSupportBuilder() {
        RegisterDTO dto = RegisterDTO.builder()
                .nom("Ben Ali")
                .prenom("Ahmed")
                .email("ahmed@example.com")
                .password("secret123")
                .build();

        assertEquals("Ben Ali", dto.getNom());
        assertEquals("Ahmed", dto.getPrenom());
    }
}
