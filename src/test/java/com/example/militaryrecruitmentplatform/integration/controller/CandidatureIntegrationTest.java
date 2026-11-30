
package com.example.militaryrecruitmentplatform.integration.controller;

import com.example.militaryrecruitmentplatform.model.*;
import com.example.militaryrecruitmentplatform.repository.CandidatureRepository;
import com.example.militaryrecruitmentplatform.repository.UniteRepository;
import com.example.militaryrecruitmentplatform.repository.UserRepository;
import com.example.militaryrecruitmentplatform.service.EmailService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CandidatureIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UniteRepository uniteRepository;

    @Autowired
    private CandidatureRepository candidatureRepository;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        uniteRepository.save(
                Unite.builder()
                        .nom("Unite Test")
                        .gouvernorat("Tunis")
                        .type("Test")
                        .build()
        );
    }

    // Test 1: Création d'une candidature et vérification en base
    @Test
    void shouldCreateCandidatureAndSaveItInDatabase() throws Exception {

        Map<String, Object> request = Map.of(
                "nom", "Ben Ali",
                "prenom", "Ahmed",
                "cin", "12345678",
                "dateNaissance", LocalDate.now().minusYears(25).toString(),
                "email", "ahmed.test@example.com",
                "telephone", "22123456",
                "diplome", "Licence",
                "etablissement", "Universite Test",
                "uniteChoisie", "Unite Test"
        );

        mockMvc.perform(post("/candidatures/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        assertTrue(candidatureRepository.existsByCin("12345678"));
        assertEquals(1, candidatureRepository.count());
    }

    // Test 2: Refus d'une candidature avec un âge invalide
    @Test
    void shouldRejectCandidatureWhenAgeIsInvalid() throws Exception {

        Map<String, Object> request = Map.of(
                "nom", "Ben Ali",
                "prenom", "Ahmed",
                "cin", "87654321",
                "dateNaissance", LocalDate.now().minusYears(17).toString(),
                "email", "minor.test@example.com",
                "telephone", "22123456",
                "diplome", "Licence",
                "etablissement", "Universite Test",
                "uniteChoisie", "Unite Test"
        );

        mockMvc.perform(post("/candidatures/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertFalse(candidatureRepository.existsByCin("87654321"));
        assertEquals(0, candidatureRepository.count());
    }

    // Test 3: Un administrateur peut récupérer une candidature par API
    @Test
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void shouldRetrieveCandidatureThroughApi() throws Exception {

        Candidature candidature = createTestCandidature(
                "11112222",
                "retrieve.test@example.com",
                null
        );

        Candidature saved = candidatureRepository.save(candidature);

        mockMvc.perform(get("/candidatures/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cin").value("11112222"))
                .andExpect(jsonPath("$.email").value("retrieve.test@example.com"));
    }

    // Test 4: Un candidat peut consulter sa propre candidature
    @Test
    @WithMockUser(username = "candidate.a@example.com", roles = "CANDIDAT")
    void shouldAllowCandidateToAccessOwnCandidature() throws Exception {

        User candidate = createTestUser("candidate.a@example.com");

        Candidature candidature = createTestCandidature(
                "22223333",
                "candidate.a.candidature@example.com",
                candidate
        );

        Candidature saved = candidatureRepository.save(candidature);

        mockMvc.perform(get("/candidatures/" + saved.getId() + "/mon-dossier"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cin").value("22223333"));
    }

    // Test 5: Un candidat ne peut pas consulter la candidature d'un autre
    @Test
    @WithMockUser(username = "candidate.a@example.com", roles = "CANDIDAT")
    void shouldDenyCandidateAccessToAnotherCandidatesCandidature()
            throws Exception {

        User candidateA = createTestUser("candidate.a@example.com");
        User candidateB = createTestUser("candidate.b@example.com");

        Candidature candidatureB = createTestCandidature(
                "33334444",
                "candidate.b.candidature@example.com",
                candidateB
        );

        Candidature saved = candidatureRepository.save(candidatureB);

        mockMvc.perform(get("/candidatures/" + saved.getId() + "/mon-dossier"))
                .andExpect(status().isForbidden());
    }

    // Helper: création d'un utilisateur de test
    private User createTestUser(String email) {

        User user = User.builder()
                .email(email)
                .passwordHash("test-password-hash")
                .nom("Test")
                .prenom("Candidate")
                .role(Role.CANDIDAT)
                .isActive(true)
                .build();

        return userRepository.save(user);
    }

    // Helper: création d'une candidature de test
    private Candidature createTestCandidature(
            String cin,
            String email,
            User candidate) {

        return Candidature.builder()
                .nom("Ben Ali")
                .prenom("Ahmed")
                .cin(cin)
                .dateNaissance(LocalDate.now().minusYears(25))
                .email(email)
                .telephone("22123456")
                .diplome("Licence")
                .etablissement("Universite Test")
                .statut(CandidatureStatut.EN_ATTENTE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .uniteChoisie(uniteRepository.findByNom("Unite Test").orElseThrow())
                .candidat(candidate)
                .build();
    }
}
