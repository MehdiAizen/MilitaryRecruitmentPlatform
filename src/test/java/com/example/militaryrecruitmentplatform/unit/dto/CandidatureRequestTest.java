
package com.example.militaryrecruitmentplatform.unit.dto;

import com.example.militaryrecruitmentplatform.dto.CandidatureRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CandidatureRequestTest {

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

    private CandidatureRequest validRequest() {
        return CandidatureRequest.builder()
                .nom("Ben Ali")
                .prenom("Ahmed")
                .cin("12345678")
                .dateNaissance(LocalDate.now().minusYears(25))
                .email("ahmed@example.com")
                .telephone("22123456")
                .diplome("Licence")
                .etablissement("Universite de Tunis")
                .uniteChoisie("Unite A")
                .build();
    }

    @Test
    void shouldAcceptValidRequest() {
        assertTrue(validator.validate(validRequest()).isEmpty());
    }

    @Test
    void shouldRejectBlankRequiredFields() {
        CandidatureRequest request = validRequest();
        request.setNom("");
        request.setPrenom(" ");
        request.setCin("");
        request.setEmail("");
        request.setTelephone("");
        request.setDiplome("");
        request.setEtablissement("");
        request.setUniteChoisie("");

        Set<?> violations = validator.validate(request);

        assertTrue(violations.size() >= 8);
    }

    @Test
    void shouldRejectInvalidCin() {
        CandidatureRequest request = validRequest();
        request.setCin("12345");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectInvalidEmail() {
        CandidatureRequest request = validRequest();
        request.setEmail("invalid-email");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectInvalidPhoneNumber() {
        CandidatureRequest request = validRequest();
        request.setTelephone("123");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectNullBirthDate() {
        CandidatureRequest request = validRequest();
        request.setDateNaissance(null);

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectUnderageCandidate() {
        CandidatureRequest request = validRequest();
        request.setDateNaissance(LocalDate.now().minusYears(17));

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectCandidateAboveMaximumAge() {
        CandidatureRequest request = validRequest();
        request.setDateNaissance(LocalDate.now().minusYears(36));

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectNameWithNumbers() {
        CandidatureRequest request = validRequest();
        request.setNom("Ahmed123");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectTooLongEmail() {
        CandidatureRequest request = validRequest();
        request.setEmail("a".repeat(95) + "@test.com");

        assertFalse(validator.validate(request).isEmpty());
    }
}
