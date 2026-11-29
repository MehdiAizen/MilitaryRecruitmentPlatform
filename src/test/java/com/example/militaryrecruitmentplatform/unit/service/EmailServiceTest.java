
package com.example.militaryrecruitmentplatform.unit.service;

import com.example.militaryrecruitmentplatform.model.*;
import com.example.militaryrecruitmentplatform.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    private MimeMessage mimeMessage;
    private EmailService emailService;
    private Candidature candidature;

    @BeforeEach
    void setUp() throws Exception {
        mimeMessage = new MimeMessage((jakarta.mail.Session) null);
        emailService = new EmailService(mailSender);

        setField("frontendUrl", "http://localhost:3000");
        setField("rhEmail", "rh@test.tn");
        setField("fromEmail", "no-reply@test.tn");

        candidature = Candidature.builder()
                .id(1L)
                .nom("Ben Ali")
                .prenom("Ahmed")
                .cin("12345678")
                .email("ahmed@test.tn")
                .telephone("22111222")
                .diplome("Licence")
                .etablissement("ISIMM")
                .statut(CandidatureStatut.EN_ATTENTE)
                .build();
    }

    private void setField(String name, Object value) throws Exception {
        Field field = EmailService.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(emailService, value);
    }

    private void mockMimeMessageCreation() {
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    void shouldSendConfirmationToAnonymousCandidate() {
        mockMimeMessageCreation();

        emailService.sendCandidatConfirmation(candidature);

        verify(mailSender).createMimeMessage();
        verify(mailSender).send(mimeMessage);
    }

    @Test
    void shouldSendConfirmationToConnectedCandidate() {
        mockMimeMessageCreation();

        User candidate = new User();
        candidate.setEmail("connected@test.tn");
        candidature.setCandidat(candidate);

        emailService.sendCandidatConfirmation(candidature);

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void shouldNotSendConfirmationWhenEmailIsMissing() {
        candidature.setEmail(null);

        emailService.sendCandidatConfirmation(candidature);

        verify(mailSender, never()).createMimeMessage();
        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void shouldSendRhNotification() {
        mockMimeMessageCreation();

        emailService.sendRHNotification(candidature);

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void shouldSendRhNotificationWithoutUnit() {
        mockMimeMessageCreation();

        candidature.setUniteChoisie(null);

        assertDoesNotThrow(() -> emailService.sendRHNotification(candidature));

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void shouldSendStatusUpdateForValidatedCandidature() {
        mockMimeMessageCreation();

        candidature.setStatut(CandidatureStatut.VALIDEE);

        emailService.sendStatutUpdate(candidature, "Dossier accepté");

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void shouldSendStatusUpdateForRejectedCandidature() {
        mockMimeMessageCreation();

        candidature.setStatut(CandidatureStatut.REJETEE);

        emailService.sendStatutUpdate(candidature, "Dossier rejeté");

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void shouldSendStatusUpdateForCandidatureUnderReview() {
        mockMimeMessageCreation();

        candidature.setStatut(CandidatureStatut.EN_EXAMEN);

        emailService.sendStatutUpdate(candidature, "En cours");

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void shouldNotSendStatusUpdateWhenEmailIsMissing() {
        candidature.setEmail(null);

        emailService.sendStatutUpdate(candidature, null);

        verify(mailSender, never()).createMimeMessage();
        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void shouldSendStatusUpdateToConnectedCandidate() {
        mockMimeMessageCreation();

        User candidate = new User();
        candidate.setEmail("connected@test.tn");
        candidature.setCandidat(candidate);
        candidature.setStatut(CandidatureStatut.VALIDEE);

        emailService.sendStatutUpdate(candidature, null);

        verify(mailSender).send(mimeMessage);
    }
}
