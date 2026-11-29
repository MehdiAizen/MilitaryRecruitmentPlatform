
package com.example.militaryrecruitmentplatform.unit.service;

import com.example.militaryrecruitmentplatform.exception.ResourceNotFoundException;
import com.example.militaryrecruitmentplatform.model.*;
import com.example.militaryrecruitmentplatform.repository.CandidatureRepository;
import com.example.militaryrecruitmentplatform.repository.UniteRepository;
import com.example.militaryrecruitmentplatform.repository.UserRepository;
import com.example.militaryrecruitmentplatform.service.CandidatureService;
import com.example.militaryrecruitmentplatform.service.EmailService;
import com.example.militaryrecruitmentplatform.testsupport.VerboseTestReporter;
import com.example.militaryrecruitmentplatform.dto.CandidatureRequest;
import java.time.LocalDate;
import org.springframework.security.core.authority.AuthorityUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith({
        MockitoExtension.class,
        VerboseTestReporter.class
})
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

    // Préparation des données communes utilisées par les tests.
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
@DisplayName("Création réussie d'une candidature par un candidat authentifié")
void shouldCreateCandidatureSuccessfully() {

    // ARRANGE
    User candidat = User.builder()
            .id(2L)
            .nom("Mansouri")
            .prenom("Ali")
            .email("ali@test.tn")
            .role(Role.CANDIDAT)
            .build();

    Unite unite = Unite.builder()
            .id(1L)
            .nom("Unite Test")
            .build();

    CandidatureRequest request = CandidatureRequest.builder()
            .nom("Mansouri")
            .prenom("Ali")
            .cin("12345678")
            .dateNaissance(LocalDate.now().minusYears(25))
            .email("ali@test.tn")
            .telephone("22123456")
            .diplome("Licence")
            .etablissement("ISIMM")
            .uniteChoisie("Unite Test")
            .documentUrls(new ArrayList<>())
            .build();

    SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                    "ali@test.tn",
                    "password",
                    AuthorityUtils.createAuthorityList("ROLE_CANDIDAT")
            )
    );

    when(userRepository.findByEmail("ali@test.tn"))
            .thenReturn(Optional.of(candidat));

    when(candidatureRepository.findByCandidat(candidat))
            .thenReturn(new ArrayList<>());

    when(candidatureRepository.existsByCin("12345678"))
            .thenReturn(false);

    when(candidatureRepository.existsByEmail("ali@test.tn"))
            .thenReturn(false);

    when(uniteRepository.findByNom("Unite Test"))
            .thenReturn(Optional.of(unite));

    when(candidatureRepository.save(any(Candidature.class)))
            .thenAnswer(invocation -> {
                Candidature saved = invocation.getArgument(0);
                saved.setId(20L);
                return saved;
            });

    try {
        // ACT
        Candidature result = candidatureService.createCandidature(request);

        // ASSERT
        assertNotNull(result);
        assertEquals(20L, result.getId());
        assertEquals("MANSOURI", result.getNom());
        assertEquals("Ali", result.getPrenom());
        assertEquals("12345678", result.getCin());
        assertEquals("ali@test.tn", result.getEmail());
        assertEquals(CandidatureStatut.EN_ATTENTE, result.getStatut());
        assertEquals(candidat, result.getCandidat());
        assertEquals(unite, result.getUniteChoisie());

        verify(candidatureRepository).save(any(Candidature.class));
        verify(emailService).sendCandidatConfirmation(any(Candidature.class));
        verify(emailService).sendRHNotification(any(Candidature.class));

    } finally {
        SecurityContextHolder.clearContext();
    }
}

    // ==========================================================
    // 1. TESTS DE VALIDATION DES CANDIDATURES
    // ==========================================================

    @Test
    @DisplayName("TEST 1 - Validation réussie d'une candidature par un commandant")
    void shouldValidateCandidatureSuccessfully() {

        // ARRANGE : préparer une candidature existante et un commandant autorisé.
        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        when(candidatureRepository.save(any(Candidature.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT : le commandant valide la candidature.
        Candidature result = candidatureService.validateCandidature(
                10L, "VALIDEE", "Dossier accepté", commandant
        );

        // ASSERT : vérifier que le statut et les informations de validation sont corrects.
        assertEquals(CandidatureStatut.VALIDEE, result.getStatut());
        assertEquals("Dossier accepté", result.getCommentaireValidation());
        assertEquals("Ahmed Ben Ali", result.getValidePar());
        assertNotNull(result.getDateValidation());
        assertEquals(1, result.getHistorique().size());

        // Vérifier que la candidature a été sauvegardée et que l'email a été envoyé.
        verify(candidatureRepository).save(candidature);
        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("TEST 2 - Refus de validation par un utilisateur non commandant")
    void shouldRejectValidationByNonCommandant() {

        // ARRANGE : créer un utilisateur RH qui ne possède pas le rôle COMMANDANT.
        User rh = User.builder()
                .role(Role.RH)
                .build();

        // ACT + ASSERT : vérifier que la validation est interdite.
        assertThrows(AccessDeniedException.class, () ->
                candidatureService.validateCandidature(
                        10L, "VALIDEE", "Commentaire", rh
                )
        );

        // Vérifier qu'aucune opération sur le repository n'a été effectuée.
        verifyNoInteractions(candidatureRepository);
    }
@Test
@DisplayName("Refus de création si le CIN existe déjà")
void shouldRejectCandidatureWithDuplicateCin() {

    User candidat = User.builder()
            .id(2L)
            .email("ali@test.tn")
            .role(Role.CANDIDAT)
            .build();

    CandidatureRequest request = CandidatureRequest.builder()
            .nom("Mansouri")
            .prenom("Ali")
            .cin("12345678")
            .dateNaissance(LocalDate.now().minusYears(25))
            .email("ali@test.tn")
            .telephone("22123456")
            .diplome("Licence")
            .etablissement("ISIMM")
            .uniteChoisie("Unite Test")
            .build();

    SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                    "ali@test.tn",
                    "password",
                    AuthorityUtils.createAuthorityList("ROLE_CANDIDAT")
            )
    );

    try {
        when(userRepository.findByEmail("ali@test.tn"))
                .thenReturn(Optional.of(candidat));

        when(candidatureRepository.findByCandidat(candidat))
                .thenReturn(new ArrayList<>());

        when(candidatureRepository.existsByCin("12345678"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> candidatureService.createCandidature(request)
        );

        assertTrue(exception.getMessage().contains("CIN"));

        verify(candidatureRepository, never()).save(any(Candidature.class));
        verifyNoInteractions(uniteRepository);

    } finally {
        SecurityContextHolder.clearContext();
    }
}
@Test
@DisplayName("Refus de création si l'email existe déjà")
void shouldRejectCandidatureWithDuplicateEmail() {

    User candidat = User.builder()
            .id(2L)
            .email("ali@test.tn")
            .role(Role.CANDIDAT)
            .build();

    CandidatureRequest request = CandidatureRequest.builder()
            .nom("Mansouri")
            .prenom("Ali")
            .cin("12345678")
            .dateNaissance(LocalDate.now().minusYears(25))
            .email("ali@test.tn")
            .telephone("22123456")
            .diplome("Licence")
            .etablissement("ISIMM")
            .uniteChoisie("Unite Test")
            .build();

    SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                    "ali@test.tn",
                    "password",
                    AuthorityUtils.createAuthorityList("ROLE_CANDIDAT")
            )
    );

    try {
        when(userRepository.findByEmail("ali@test.tn"))
                .thenReturn(Optional.of(candidat));

        when(candidatureRepository.findByCandidat(candidat))
                .thenReturn(new ArrayList<>());

        when(candidatureRepository.existsByCin("12345678"))
                .thenReturn(false);

        when(candidatureRepository.existsByEmail("ali@test.tn"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> candidatureService.createCandidature(request)
        );

        assertTrue(exception.getMessage().contains("email"));

        verify(candidatureRepository, never()).save(any(Candidature.class));
        verifyNoInteractions(uniteRepository);

    } finally {
        SecurityContextHolder.clearContext();
    }
}
@Test
@DisplayName("Refus de création si le candidat a moins de 18 ans")
void shouldRejectCandidatureWhenAgeIsBelowMinimum() {

    User candidat = User.builder()
            .id(2L)
            .email("ali@test.tn")
            .role(Role.CANDIDAT)
            .build();

    CandidatureRequest request = CandidatureRequest.builder()
            .nom("Mansouri")
            .prenom("Ali")
            .cin("12345678")
            .dateNaissance(LocalDate.now().minusYears(17))
            .email("ali@test.tn")
            .telephone("22123456")
            .diplome("Licence")
            .etablissement("ISIMM")
            .uniteChoisie("Unite Test")
            .build();

    SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                    "ali@test.tn",
                    "password",
                    AuthorityUtils.createAuthorityList("ROLE_CANDIDAT")
            )
    );

    try {
        when(userRepository.findByEmail("ali@test.tn"))
                .thenReturn(Optional.of(candidat));

        when(candidatureRepository.findByCandidat(candidat))
                .thenReturn(new ArrayList<>());

        when(candidatureRepository.existsByCin("12345678"))
                .thenReturn(false);

        when(candidatureRepository.existsByEmail("ali@test.tn"))
                .thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> candidatureService.createCandidature(request)
        );

        assertTrue(exception.getMessage().toLowerCase().contains("18"));

        verify(candidatureRepository, never()).save(any(Candidature.class));
        verifyNoInteractions(uniteRepository);

    } finally {
        SecurityContextHolder.clearContext();
    }
}
    @Test
    @DisplayName("TEST 3 - Refus de validation lorsque le commandant est absent")
    void shouldRejectNullValidator() {

        // ARRANGE : aucun utilisateur n'est fourni comme auteur de validation.

        // ACT + ASSERT : le service doit refuser la validation.
        assertThrows(AccessDeniedException.class, () ->
                candidatureService.validateCandidature(
                        10L, "VALIDEE", "Commentaire", null
                )
        );

        // Vérifier que le repository n'a pas été utilisé.
        verifyNoInteractions(candidatureRepository);
    }

    @Test
    @DisplayName("TEST 4 - Détection d'une candidature inexistante lors de la validation")
    void shouldThrowExceptionWhenCandidatureDoesNotExist() {

        // ARRANGE : simuler une candidature introuvable dans la base de données.
        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.empty());

        // ACT + ASSERT : vérifier que ResourceNotFoundException est déclenchée.
        assertThrows(ResourceNotFoundException.class, () ->
                candidatureService.validateCandidature(
                        10L, "VALIDEE", "Commentaire", commandant
                )
        );
    }

    @Test
    @DisplayName("TEST 5 - Refus de modification d'une candidature déjà traitée")
    void shouldRejectAlreadyProcessedCandidature() {

        // ARRANGE : la candidature possède déjà le statut REJETEE.
        candidature.setStatut(CandidatureStatut.REJETEE);

        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        // ACT + ASSERT : une nouvelle validation doit être refusée.
        assertThrows(IllegalStateException.class, () ->
                candidatureService.validateCandidature(
                        10L, "VALIDEE", "Commentaire", commandant
                )
        );

        // Vérifier que la candidature n'a pas été sauvegardée.
        verify(candidatureRepository, never()).save(any());
    }

    @Test
    @DisplayName("TEST 6 - Refus d'une décision de validation invalide")
    void shouldRejectInvalidDecision() {

        // ARRANGE : simuler une candidature existante.
        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        // ACT + ASSERT : EN_ATTENTE n'est pas une décision finale valide.
        assertThrows(IllegalArgumentException.class, () ->
                candidatureService.validateCandidature(
                        10L, "EN_ATTENTE", "Commentaire", commandant
                )
        );

        // Vérifier qu'aucune sauvegarde n'a été effectuée.
        verify(candidatureRepository, never()).save(any());
    }

    // ==========================================================
    // 2. TESTS DE MISE EN EXAMEN DES CANDIDATURES
    // ==========================================================

    @Test
    @DisplayName("TEST 7 - Mise en examen d'une candidature par un RH")
    void shouldPutCandidatureUnderReviewByRH() {

        // ARRANGE : créer un utilisateur RH autorisé.
        User rh = User.builder()
                .id(2L)
                .email("rh@test.tn")
                .role(Role.RH)
                .build();

        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        when(candidatureRepository.save(any(Candidature.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT : le RH met la candidature en examen.
        Candidature result = candidatureService.mettreEnExamen(
                10L, rh, "Dossier en cours d'examen"
        );

        // ASSERT : vérifier le nouveau statut et l'historique.
        assertEquals(CandidatureStatut.EN_EXAMEN, result.getStatut());
        assertEquals(1, result.getHistorique().size());

        // Vérifier la sauvegarde et la notification par email.
        verify(candidatureRepository).save(candidature);
        verify(emailService).sendStatutUpdate(
                candidature, "Dossier en cours d'examen"
        );
    }

    @Test
    @DisplayName("TEST 8 - Mise en examen d'une candidature par un commandant")
    void shouldPutCandidatureUnderReviewByCommandant() {

        // ARRANGE : simuler une candidature existante.
        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        when(candidatureRepository.save(any(Candidature.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT : le commandant met la candidature en examen.
        Candidature result = candidatureService.mettreEnExamen(
                10L, commandant, "Examen du dossier"
        );

        // ASSERT : vérifier que le statut devient EN_EXAMEN.
        assertEquals(CandidatureStatut.EN_EXAMEN, result.getStatut());

        // Vérifier la sauvegarde.
        verify(candidatureRepository).save(candidature);
    }

    @Test
    @DisplayName("TEST 9 - Refus de mise en examen par un candidat")
    void shouldRejectUnderReviewByCandidate() {

        // ARRANGE : créer un utilisateur ayant le rôle CANDIDAT.
        User candidat = User.builder()
                .role(Role.CANDIDAT)
                .build();

        // ACT + ASSERT : un candidat ne peut pas mettre une candidature en examen.
        assertThrows(AccessDeniedException.class, () ->
                candidatureService.mettreEnExamen(
                        10L, candidat, "Commentaire"
                )
        );

        // Vérifier qu'aucune opération sur le repository n'a été réalisée.
        verifyNoInteractions(candidatureRepository);
    }

    @Test
    @DisplayName("TEST 10 - Refus de mise en examen sans auteur")
    void shouldRejectUnderReviewWithNullAuthor() {

        // ARRANGE : aucun utilisateur n'est fourni.

        // ACT + ASSERT : vérifier que l'accès est refusé.
        assertThrows(AccessDeniedException.class, () ->
                candidatureService.mettreEnExamen(
                        10L, null, "Commentaire"
                )
        );

        verifyNoInteractions(candidatureRepository);
    }

    @Test
    @DisplayName("TEST 11 - Refus de remise en examen d'une candidature déjà traitée")
    void shouldRejectAlreadyProcessedCandidatureForReview() {

        // ARRANGE : la candidature possède déjà le statut EN_EXAMEN.
        candidature.setStatut(CandidatureStatut.EN_EXAMEN);

        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        // ACT + ASSERT : vérifier que le traitement est refusé.
        assertThrows(IllegalStateException.class, () ->
                candidatureService.mettreEnExamen(
                        10L, commandant, "Commentaire"
                )
        );

        // Vérifier qu'aucune nouvelle sauvegarde n'a été réalisée.
        verify(candidatureRepository, never()).save(any());
    }

    // ==========================================================
    // 3. TESTS DE RECUPERATION ET SUPPRESSION
    // ==========================================================

    @Test
    @DisplayName("TEST 12 - Détection d'une candidature inexistante lors de la récupération")
    void shouldThrowExceptionWhenCandidatureNotFound() {

        // ARRANGE : l'identifiant 999 ne correspond à aucune candidature.
        when(candidatureRepository.findById(999L))
                .thenReturn(Optional.empty());

        // ACT + ASSERT : vérifier que ResourceNotFoundException est déclenchée.
        assertThrows(ResourceNotFoundException.class,
                () -> candidatureService.getCandidatureById(999L));
    }

    @Test
    @DisplayName("TEST 13 - Suppression réussie d'une candidature existante")
    void shouldDeleteCandidatureSuccessfully() {

        // ARRANGE : simuler une candidature existante.
        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(candidature));

        // ACT : demander au service de supprimer la candidature.
        candidatureService.deleteCandidature(10L);

        // ASSERT : vérifier que le repository a reçu l'ordre de suppression.
        verify(candidatureRepository).delete(candidature);
    }

    // ==========================================================
    // 4. TEST DES STATISTIQUES PAR UNITE
    // ==========================================================

    @Test
    @DisplayName("TEST 14 - Vérification du calcul des statistiques par unité")
    void shouldCalculateStatisticsByUnit() {

        // ARRANGE : créer une unité et deux candidatures qui lui appartiennent.
        Unite unite = Unite.builder()
                .nom("Unite Alpha")
                .build();

        Candidature candidature1 = new Candidature();
        candidature1.setUniteChoisie(unite);

        Candidature candidature2 = new Candidature();
        candidature2.setUniteChoisie(unite);

        // Simuler la récupération des deux candidatures.
        when(candidatureRepository.findAll())
                .thenReturn(List.of(candidature1, candidature2));

        // ACT : calculer le nombre de candidatures par unité.
        var result = candidatureService.getStatistiquesByUnite();

        // ASSERT : vérifier que l'unité Alpha possède deux candidatures.
        assertEquals(2L, result.get("Unite Alpha"));
    }

    // ==========================================================
    // 5. TEST DE SECURITE ET CONTROLE D'ACCES
    // ==========================================================

    @Test
    @DisplayName("TEST 15 - Interdiction d'accéder à la candidature d'un autre candidat")
    void shouldDenyAccessToAnotherCandidateCandidature() {

        // ARRANGE : créer deux candidats différents.
        User currentUser = User.builder()
                .id(1L)
                .email("candidat1@test.tn")
                .role(Role.CANDIDAT)
                .build();

        User otherCandidate = User.builder()
                .id(2L)
                .email("candidat2@test.tn")
                .role(Role.CANDIDAT)
                .build();

        // La candidature appartient au deuxième candidat.
        Candidature otherCandidature = new Candidature();
        otherCandidature.setCandidat(otherCandidate);

        // Simuler l'identification du premier candidat.
        when(userRepository.findByEmail("candidat1@test.tn"))
                .thenReturn(Optional.of(currentUser));

        when(candidatureRepository.findById(10L))
                .thenReturn(Optional.of(otherCandidature));

        // Installer l'authentification du premier candidat dans le contexte Spring Security.
        var authentication = new UsernamePasswordAuthenticationToken(
                "candidat1@test.tn",
                null,
                java.util.Collections.emptyList()
        );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        try {

            // ACT + ASSERT : le candidat 1 tente d'accéder à la candidature du candidat 2.
            // Le système doit déclencher AccessDeniedException.
            assertThrows(AccessDeniedException.class,
                    () -> candidatureService.getMyCandidatureById(10L));

        } finally {

            // Nettoyer le contexte de sécurité après le test.
            // Cela évite de contaminer les autres tests.
            SecurityContextHolder.clearContext();
        }
    }

    // ==========================================================
    // 6. TESTS SUPPLEMENTAIRES DE RECUPERATION
    // ==========================================================

    @Test
    @DisplayName("TEST 16 - Récupération de toutes les candidatures")
    void shouldGetAllCandidatures() {

        List<Candidature> candidatures = List.of(candidature);

        when(candidatureRepository.findAll())
                .thenReturn(candidatures);

        List<Candidature> result =
                candidatureService.getAllCandidatures();

        assertEquals(1, result.size());
        assertEquals(candidature, result.get(0));

        verify(candidatureRepository).findAll();
    }

    @Test
    @DisplayName("TEST 17 - Récupération des candidatures par statut")
    void shouldGetCandidaturesByStatut() {

        when(candidatureRepository.findByStatut(
                CandidatureStatut.EN_ATTENTE))
                .thenReturn(List.of(candidature));

        List<Candidature> result =
                candidatureService.getCandidaturesByStatut(
                        CandidatureStatut.EN_ATTENTE);

        assertEquals(1, result.size());
        assertEquals(CandidatureStatut.EN_ATTENTE,
                result.get(0).getStatut());

        verify(candidatureRepository)
                .findByStatut(CandidatureStatut.EN_ATTENTE);
    }

    @Test
    @DisplayName("TEST 18 - Récupération des candidatures par unité")
    void shouldGetCandidaturesByUnite() {

        when(candidatureRepository.findByUniteChoisieNom("Unite Alpha"))
                .thenReturn(List.of(candidature));

        List<Candidature> result =
                candidatureService.getCandidaturesByUnite("Unite Alpha");

        assertEquals(1, result.size());

        verify(candidatureRepository)
                .findByUniteChoisieNom("Unite Alpha");
    }

    @Test
    @DisplayName("TEST 19 - Statistiques avec une unité non spécifiée")
    void shouldCalculateStatisticsWithNullUnit() {

        Candidature candidatureWithoutUnit = new Candidature();
        candidatureWithoutUnit.setUniteChoisie(null);

        when(candidatureRepository.findAll())
                .thenReturn(List.of(candidatureWithoutUnit));

        var result = candidatureService.getStatistiquesByUnite();

        assertEquals(1L, result.get("Non spécifiée"));
    }

    @Test
    @DisplayName("TEST 20 - Suppression d'une candidature inexistante")
    void shouldThrowExceptionWhenDeletingNonExistingCandidature() {

        when(candidatureRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> candidatureService.deleteCandidature(999L));

        verify(candidatureRepository, never())
                .delete(any(Candidature.class));
    }

}
