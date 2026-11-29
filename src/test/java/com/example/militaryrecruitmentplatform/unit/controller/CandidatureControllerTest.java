
package com.example.militaryrecruitmentplatform.unit.controller;

import com.example.militaryrecruitmentplatform.controller.CandidatureController;
import com.example.militaryrecruitmentplatform.dto.CandidatureRequest;
import com.example.militaryrecruitmentplatform.dto.CandidatureSummaryDTO;
import com.example.militaryrecruitmentplatform.model.Candidature;
import com.example.militaryrecruitmentplatform.model.User;
import com.example.militaryrecruitmentplatform.repository.UserRepository;
import com.example.militaryrecruitmentplatform.service.CandidatureService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidatureControllerTest {

    @Mock
    private CandidatureService candidatureService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CandidatureController candidatureController;

    private User currentUser;

    @BeforeEach
    void setUp() {
        currentUser = mock(User.class);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@test.com", null
                )
        );
    }

    @AfterEach
    void cleanUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldGetAllCandidatures() {
        List<Candidature> candidatures = List.of(
                mock(Candidature.class),
                mock(Candidature.class)
        );

        when(candidatureService.getAllCandidatures())
                .thenReturn(candidatures);

        ResponseEntity<List<Candidature>> response =
                candidatureController.getAllCandidatures();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(candidatures, response.getBody());

        verify(candidatureService).getAllCandidatures();
    }

    @Test
    void shouldGetCandidatureById() {
        Candidature candidature = mock(Candidature.class);

        when(candidatureService.getCandidatureById(1L))
                .thenReturn(candidature);

        ResponseEntity<Candidature> response =
                candidatureController.getCandidatureById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidature, response.getBody());

        verify(candidatureService).getCandidatureById(1L);
    }

    @Test
    void shouldCreateCandidature() {
        CandidatureRequest request = mock(CandidatureRequest.class);
        Candidature candidature = mock(Candidature.class);

        when(candidatureService.createCandidature(request))
                .thenReturn(candidature);

        ResponseEntity<Candidature> response =
                candidatureController.createCandidature(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidature, response.getBody());

        verify(candidatureService).createCandidature(request);
    }

    @Test
    void shouldValidateCandidature() {
        Candidature candidature = mock(Candidature.class);

        when(userRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(currentUser));

        when(candidatureService.validateCandidature(
                1L, "APPROVED", "Dossier validé", currentUser
        )).thenReturn(candidature);

        ResponseEntity<Candidature> response =
                candidatureController.validateCandidature(
                        1L, "APPROVED", "Dossier validé"
                );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidature, response.getBody());

        verify(userRepository).findByEmail("admin@test.com");
        verify(candidatureService).validateCandidature(
                1L, "APPROVED", "Dossier validé", currentUser
        );
    }

    @Test
    void shouldPutCandidatureInExamination() {
        Candidature candidature = mock(Candidature.class);

        when(userRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.of(currentUser));

        when(candidatureService.mettreEnExamen(
                1L, currentUser, "Examen du dossier"
        )).thenReturn(candidature);

        ResponseEntity<Candidature> response =
                candidatureController.mettreEnExamen(
                        1L, "Examen du dossier"
                );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidature, response.getBody());

        verify(userRepository).findByEmail("admin@test.com");
        verify(candidatureService).mettreEnExamen(
                1L, currentUser, "Examen du dossier"
        );
    }

    @Test
    void shouldGetMyCandidatures() {
        List<CandidatureSummaryDTO> candidatures = List.of(
                mock(CandidatureSummaryDTO.class)
        );

        when(candidatureService.getMyCandidatures())
                .thenReturn(candidatures);

        ResponseEntity<List<CandidatureSummaryDTO>> response =
                candidatureController.getMyCandidatures();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(candidatures, response.getBody());

        verify(candidatureService).getMyCandidatures();
    }

    @Test
    void shouldGetMyCandidatureDetail() {
        Candidature candidature = mock(Candidature.class);

        when(candidatureService.getMyCandidatureById(1L))
                .thenReturn(candidature);

        ResponseEntity<Candidature> response =
                candidatureController.getMyCandidatureDetail(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidature, response.getBody());

        verify(candidatureService).getMyCandidatureById(1L);
    }

    @Test
    void shouldUpdateMyCandidature() {
        CandidatureRequest request = mock(CandidatureRequest.class);
        Candidature candidature = mock(Candidature.class);

        when(candidatureService.updateMyCandidature(1L, request))
                .thenReturn(candidature);

        ResponseEntity<Candidature> response =
                candidatureController.updateMyCandidature(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidature, response.getBody());

        verify(candidatureService).updateMyCandidature(1L, request);
    }

    @Test
    void shouldSignCandidature() {
        Candidature candidature = mock(Candidature.class);

        when(candidatureService.signerCandidature(1L))
                .thenReturn(candidature);

        ResponseEntity<Candidature> response =
                candidatureController.signerCandidature(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidature, response.getBody());

        verify(candidatureService).signerCandidature(1L);
    }

    @Test
    void shouldThrowExceptionWhenCurrentUserDoesNotExist() {
        when(userRepository.findByEmail("admin@test.com"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> candidatureController.validateCandidature(
                        1L, "APPROVED", "Dossier validé"
                )
        );

        assertTrue(exception.getMessage().contains("admin@test.com"));

        verify(userRepository).findByEmail("admin@test.com");
        verifyNoInteractions(candidatureService);
    }
}
