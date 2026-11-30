
package com.example.militaryrecruitmentplatform.unit.dto;

import com.example.militaryrecruitmentplatform.dto.UserRequest;
import com.example.militaryrecruitmentplatform.model.Role;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private UserRequest validRequest() {
        return UserRequest.builder()
                .email("user@example.com")
                .password("Password1!")
                .nom("Ben Ali")
                .prenom("Ahmed")
                .role(Role.CANDIDAT)
                .build();
    }

    @Test
    void shouldAcceptValidRequest() {
        assertTrue(validator.validate(validRequest()).isEmpty());
    }

    @Test
    void shouldAcceptRequestWithoutPasswordForUpdate() {
        UserRequest request = validRequest();
        request.setPassword(null);

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankEmail() {
        UserRequest request = validRequest();
        request.setEmail(" ");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectInvalidEmail() {
        UserRequest request = validRequest();
        request.setEmail("invalid-email");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectEmailLongerThanOneHundredCharacters() {
        UserRequest request = validRequest();
        request.setEmail("a".repeat(90) + "@example.com");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldAcceptValidPassword() {
        UserRequest request = validRequest();
        request.setPassword("Password1!");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectPasswordWithoutUppercase() {
        UserRequest request = validRequest();
        request.setPassword("password1!");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectPasswordWithoutLowercase() {
        UserRequest request = validRequest();
        request.setPassword("PASSWORD1!");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectPasswordWithoutDigit() {
        UserRequest request = validRequest();
        request.setPassword("Password!");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectPasswordWithoutSpecialCharacter() {
        UserRequest request = validRequest();
        request.setPassword("Password123");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectPasswordShorterThanEightCharacters() {
        UserRequest request = validRequest();
        request.setPassword("Pass1!");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectPasswordContainingWhitespace() {
        UserRequest request = validRequest();
        request.setPassword("Pass word1!");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankNom() {
        UserRequest request = validRequest();
        request.setNom(" ");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectNomShorterThanTwoCharacters() {
        UserRequest request = validRequest();
        request.setNom("A");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectNomLongerThanFiftyCharacters() {
        UserRequest request = validRequest();
        request.setNom("A".repeat(51));

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectNomContainingNumbers() {
        UserRequest request = validRequest();
        request.setNom("Ben123");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankPrenom() {
        UserRequest request = validRequest();
        request.setPrenom(" ");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectPrenomContainingNumbers() {
        UserRequest request = validRequest();
        request.setPrenom("Ahmed123");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectNullRole() {
        UserRequest request = validRequest();
        request.setRole(null);

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldAcceptAllDefinedRoles() {
        for (Role role : Role.values()) {
            UserRequest request = validRequest();
            request.setRole(role);

            assertTrue(validator.validate(request).isEmpty(),
                    "Role should be accepted: " + role);
        }
    }
}
