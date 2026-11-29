
package com.example.militaryrecruitmentplatform.service;

import com.example.militaryrecruitmentplatform.exception.ResourceNotFoundException;
import com.example.militaryrecruitmentplatform.model.*;
import com.example.militaryrecruitmentplatform.repository.CandidatureRepository;
import com.example.militaryrecruitmentplatform.repository.UniteRepository;
import com.example.militaryrecruitmentplatform.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.access.AccessDeniedException;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidatureServiceTest {

    @Mock
    private CandidatureRepository candidatureRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private UniteRepository uniteRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private CandidatureService candidatureService;

    private User commandant;
    private Candidature candidature;

    @BeforeEach
    void setUp() {
        commandant = User.builder()
                .id(1L)
                .nom("Ben Ali")
                .prenom("Ahmed")
                .email("commandant@test.tn")
                .role(Role.COMMANDANT)
                .build();

        candidature = Candidature.builder()
                .id(10L)
                .nom("Mansouri")
                .prenom("Ali")
                .email("ali@test.tn")
                .statut(CandidatureStatut.EN_ATTENTE)
                .historique(new ArrayList<>())
                .build();
    }

    @Test
    void shouldValidateCandidatureSuccessfully() {
        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        when(candidatureRepository.save(any(Candidature.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Candidature result = candidatureService.validateCandidature(
                10L, "VALIDEE", "Dossier accepté", commandant
        );

        assertEquals(CandidatureStatut.VALIDEE, result.getStatut());
        assertEquals("Dossier accepté", result.getCommentaireValidation());
        assertEquals("Ahmed Ben Ali", result.getValidePar());
        assertNotNull(result.getDateValidation());
        assertEquals(1, result.getHistorique().size());

        verify(candidatureRepository).save(candidature);
        verify(mailSender).send(any(org.springframework.mail.SimpleMailMessage.class));
    }

    @Test
    void shouldRejectValidationByNonCommandant() {
        User rh = User.builder()
                .role(Role.RH)
                .build();

        assertThrows(AccessDeniedException.class, () ->
                candidatureService.validateCandidature(
                        10L, "VALIDEE", "Commentaire", rh
                )
        );

        verifyNoInteractions(candidatureRepository);
    }

    @Test
    void shouldRejectNullValidator() {
        assertThrows(AccessDeniedException.class, () ->
                candidatureService.validateCandidature(
                        10L, "VALIDEE", "Commentaire", null
                )
        );

        verifyNoInteractions(candidatureRepository);
    }

    @Test
    void shouldThrowExceptionWhenCandidatureDoesNotExist() {
        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                candidatureService.validateCandidature(
                        10L, "VALIDEE", "Commentaire", commandant
                )
        );
    }

    @Test
    void shouldRejectAlreadyProcessedCandidature() {
        candidature.setStatut(CandidatureStatut.REJETEE);

        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        assertThrows(IllegalStateException.class, () ->
                candidatureService.validateCandidature(
                        10L, "VALIDEE", "Commentaire", commandant
                )
        );

        verify(candidatureRepository, never()).save(any());
    }

    @Test
    void shouldRejectInvalidDecision() {
        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        assertThrows(IllegalArgumentException.class, () ->
                candidatureService.validateCandidature(
                        10L, "EN_ATTENTE", "Commentaire", commandant
                )
        );

        verify(candidatureRepository, never()).save(any());
    }

    // TESTS DE LA MISE EN EXAMEN

    @Test
    void shouldPutCandidatureUnderReviewByRH() {
        User rh = User.builder()
                .id(2L)
                .email("rh@test.tn")
                .role(Role.RH)
                .build();

        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        when(candidatureRepository.save(any(Candidature.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Candidature result = candidatureService.mettreEnExamen(
                10L, rh, "Dossier en cours d'examen"
        );

        assertEquals(CandidatureStatut.EN_EXAMEN, result.getStatut());
        assertEquals(1, result.getHistorique().size());

        verify(candidatureRepository).save(candidature);
        verify(emailService).sendStatutUpdate(candidature, "Dossier en cours d'examen");
    }

    @Test
    void shouldPutCandidatureUnderReviewByCommandant() {
        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        when(candidatureRepository.save(any(Candidature.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Candidature result = candidatureService.mettreEnExamen(
                10L, commandant, "Examen du dossier"
        );

        assertEquals(CandidatureStatut.EN_EXAMEN, result.getStatut());

        verify(candidatureRepository).save(candidature);
    }

    @Test
    void shouldRejectUnderReviewByCandidate() {
        User candidat = User.builder()
                .role(Role.CANDIDAT)
                .build();

        assertThrows(AccessDeniedException.class, () ->
                candidatureService.mettreEnExamen(
                        10L, candidat, "Commentaire"
                )
        );

        verifyNoInteractions(candidatureRepository);
    }

    @Test
    void shouldRejectUnderReviewWithNullAuthor() {
        assertThrows(AccessDeniedException.class, () ->
                candidatureService.mettreEnExamen(
                        10L, null, "Commentaire"
                )
        );

        verifyNoInteractions(candidatureRepository);
    }

    @Test
    void shouldRejectAlreadyProcessedCandidatureForReview() {
        candidature.setStatut(CandidatureStatut.EN_EXAMEN);

        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        assertThrows(IllegalStateException.class, () ->
                candidatureService.mettreEnExamen(
                        10L, commandant, "Commentaire"
                )
        );

        verify(candidatureRepository, never()).save(any());
    }

}
