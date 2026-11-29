
package com.example.militaryrecruitmentplatform.unit.controller;

import com.example.militaryrecruitmentplatform.controller.CandidatureController;
import com.example.militaryrecruitmentplatform.repository.UserRepository;
import com.example.militaryrecruitmentplatform.security.JwtAuthenticationFilter;
import com.example.militaryrecruitmentplatform.security.JwtTokenProvider;
import com.example.militaryrecruitmentplatform.security.LoginAttemptService;
import com.example.militaryrecruitmentplatform.security.RateLimitingFilter;
import com.example.militaryrecruitmentplatform.security.SecurityConfig;
import com.example.militaryrecruitmentplatform.security.SecurityHeadersFilter;
import com.example.militaryrecruitmentplatform.service.CandidatureService;
import com.example.militaryrecruitmentplatform.testsupport.VerboseTestReporter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CandidatureController.class)
@AutoConfigureMockMvc(addFilters = true)
@Import({SecurityConfig.class, CandidatureControllerTest.FilterTestConfig.class})
@ExtendWith(VerboseTestReporter.class)
class CandidatureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CandidatureService candidatureService;

    @MockBean
    private UserRepository userRepository;

    // Ã‰vite le problÃ¨me du mÃ©tamodÃ¨le JPA vide
    @MockBean(name = "jpaMappingContext")
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    // DÃ©pendances des filtres de sÃ©curitÃ©
    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private UserDetailsService userDetailsService;

    @MockBean
    private LoginAttemptService loginAttemptService;

    // DÃ©sactive l'enregistrement Servlet des filtres.
    // Ils restent utilisÃ©s dans la chaÃ®ne Spring Security.
    @TestConfiguration
    static class FilterTestConfig {

        @Bean
        FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
                JwtAuthenticationFilter filter) {
            FilterRegistrationBean<JwtAuthenticationFilter> registration =
                    new FilterRegistrationBean<>(filter);
            registration.setEnabled(false);
            return registration;
        }

        @Bean
        FilterRegistrationBean<SecurityHeadersFilter> headersFilterRegistration(
                SecurityHeadersFilter filter) {
            FilterRegistrationBean<SecurityHeadersFilter> registration =
                    new FilterRegistrationBean<>(filter);
            registration.setEnabled(false);
            return registration;
        }

        @Bean
        FilterRegistrationBean<RateLimitingFilter> rateFilterRegistration(
                RateLimitingFilter filter) {
            FilterRegistrationBean<RateLimitingFilter> registration =
                    new FilterRegistrationBean<>(filter);
            registration.setEnabled(false);
            return registration;
        }
    }

    // TEST 1 : un utilisateur non authentifiÃ© ne peut pas accÃ©der aux candidatures
    @Test
    @DisplayName("TEST 1 - Refuser l'accÃ¨s Ã  un utilisateur non authentifiÃ©")
    void shouldRejectUnauthenticatedUser() throws Exception {

        // ARRANGE : aucune authentification n'est fournie.

        // ACT : l'utilisateur tente d'accÃ©der Ã  la liste des candidatures.
        mockMvc.perform(get("/candidatures"))

                // ASSERT : l'accÃ¨s doit Ãªtre refusÃ©.
                .andExpect(status().isForbidden());
    }

    // TEST 2 : un responsable RH peut consulter toutes les candidatures
    @Test
    @WithMockUser(roles = "RH")
    @DisplayName("TEST 2 - Autoriser RH Ã  consulter toutes les candidatures")
    void shouldAllowRHToGetAllCandidatures() throws Exception {

        // ARRANGE : le service retourne une liste vide.
        when(candidatureService.getAllCandidatures())
                .thenReturn(Collections.emptyList());

        // ACT : RH demande la liste de toutes les candidatures.
        mockMvc.perform(get("/candidatures"))

                // ASSERT : la requÃªte doit rÃ©ussir.
                .andExpect(status().isOk());
    }

    // TEST 3 : un candidat ne peut pas consulter toutes les candidatures
    @Test
    @WithMockUser(roles = "CANDIDAT")
    @DisplayName("TEST 3 - Refuser au candidat l'accÃ¨s Ã  toutes les candidatures")
    void shouldRejectCandidateAccessToAllCandidatures() throws Exception {

        // ARRANGE : l'utilisateur possÃ¨de uniquement le rÃ´le CANDIDAT.

        // ACT : il tente de consulter toutes les candidatures.
        mockMvc.perform(get("/candidatures"))

                // ASSERT : l'accÃ¨s doit Ãªtre refusÃ©.
                .andExpect(status().isForbidden());
    }

    // TEST 4 : un candidat peut consulter ses propres candidatures
    @Test
    @WithMockUser(roles = "CANDIDAT")
    @DisplayName("TEST 4 - Autoriser le candidat Ã  consulter ses candidatures")
    void shouldAllowCandidateToGetMyCandidatures() throws Exception {

        // ARRANGE : le service retourne les candidatures personnelles.
        when(candidatureService.getMyCandidatures())
                .thenReturn(Collections.emptyList());

        // ACT : le candidat consulte ses propres candidatures.
        mockMvc.perform(get("/candidatures/mes-candidatures"))

                // ASSERT : la requÃªte doit rÃ©ussir.
                .andExpect(status().isOk());
    }

    // TEST 5 : RH ne peut pas consulter les candidatures personnelles d'un candidat
    @Test
    @WithMockUser(roles = "RH")
    @DisplayName("TEST 5 - Refuser Ã  RH l'accÃ¨s aux candidatures personnelles")
    void shouldRejectRHAccessToMyCandidatures() throws Exception {

        // ARRANGE : l'utilisateur possÃ¨de le rÃ´le RH.

        // ACT : il tente d'accÃ©der Ã  l'espace personnel du candidat.
        mockMvc.perform(get("/candidatures/mes-candidatures"))

                // ASSERT : l'accÃ¨s doit Ãªtre refusÃ©.
                .andExpect(status().isForbidden());
    }
}

