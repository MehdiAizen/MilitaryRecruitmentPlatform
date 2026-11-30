
package com.example.militaryrecruitmentplatform.unit.dto;

import com.example.militaryrecruitmentplatform.dto.UniteRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UniteRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldAcceptValidRequest() {
        UniteRequest request = UniteRequest.builder()
                .nom("Unite Centrale")
                .gouvernorat("Tunis")
                .type("Militaire")
                .build();

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankNom() {
        UniteRequest request = new UniteRequest("", "Tunis", "Militaire");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectNomShorterThanTwoCharacters() {
        UniteRequest request = new UniteRequest("A", "Tunis", "Militaire");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectNomLongerThanOneHundredCharacters() {
        UniteRequest request = new UniteRequest(
                "A".repeat(101), "Tunis", "Militaire"
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankGouvernorat() {
        UniteRequest request = new UniteRequest("Unite", " ", "Militaire");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectGouvernoratShorterThanTwoCharacters() {
        UniteRequest request = new UniteRequest("Unite", "T", "Militaire");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectGouvernoratLongerThanFiftyCharacters() {
        UniteRequest request = new UniteRequest(
                "Unite", "A".repeat(51), "Militaire"
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankType() {
        UniteRequest request = new UniteRequest("Unite", "Tunis", "");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectTypeShorterThanTwoCharacters() {
        UniteRequest request = new UniteRequest("Unite", "Tunis", "A");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectTypeLongerThanFiftyCharacters() {
        UniteRequest request = new UniteRequest(
                "Unite", "Tunis", "A".repeat(51)
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldAcceptValuesAtMinimumLength() {
        UniteRequest request = new UniteRequest("AB", "TN", "AB");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldAcceptValuesAtMaximumLength() {
        UniteRequest request = new UniteRequest(
                "A".repeat(100),
                "T".repeat(50),
                "M".repeat(50)
        );

        assertTrue(validator.validate(request).isEmpty());
    }
}
