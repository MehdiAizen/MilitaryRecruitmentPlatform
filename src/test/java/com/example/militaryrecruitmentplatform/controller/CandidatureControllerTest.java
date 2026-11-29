
package com.example.militaryrecruitmentplatform.controller;

import com.example.militaryrecruitmentplatform.repository.UserRepository;
import com.example.militaryrecruitmentplatform.security.JwtAuthenticationFilter;
import com.example.militaryrecruitmentplatform.security.JwtTokenProvider;
import com.example.militaryrecruitmentplatform.security.LoginAttemptService;
import com.example.militaryrecruitmentplatform.security.RateLimitingFilter;
import com.example.militaryrecruitmentplatform.security.SecurityConfig;
import com.example.militaryrecruitmentplatform.security.SecurityHeadersFilter;
import com.example.militaryrecruitmentplatform.service.CandidatureService;

import org.junit.jupiter.api.Test;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;

@WebMvcTest(CandidatureController.class)
@AutoConfigureMockMvc(addFilters = true)
@Import({SecurityConfig.class, CandidatureControllerTest.FilterTestConfig.class})
class CandidatureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CandidatureService candidatureService;

    @MockBean
    private UserRepository userRepository;

    // Évite le problème du métamodèle JPA vide
    @MockBean(name = "jpaMappingContext")
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    // Dépendances des filtres
    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private UserDetailsService userDetailsService;

    @MockBean
    private LoginAttemptService loginAttemptService;

    // Désactive l'enregistrement Servlet des filtres.
    // Ils restent utilisés dans la chaîne Spring Security.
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

    // TEST 1 : utilisateur non authentifié
    @Test
    void shouldRejectUnauthenticatedUser() throws Exception {
        mockMvc.perform(get("/candidatures"))
                .andExpect(status().isForbidden());
    }

    // TEST 2 : RH peut consulter toutes les candidatures
    @Test
    @org.springframework.security.test.context.support.WithMockUser(roles = "RH")
    void shouldAllowRHToGetAllCandidatures() throws Exception {

        when(candidatureService.getAllCandidatures())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/candidatures"))
                .andExpect(status().isOk());
    }

    // TEST 3 : CANDIDAT ne peut pas consulter toutes les candidatures
    @Test
    @org.springframework.security.test.context.support.WithMockUser(roles = "CANDIDAT")
    void shouldRejectCandidateAccessToAllCandidatures() throws Exception {

        mockMvc.perform(get("/candidatures"))
                .andExpect(status().isForbidden());
    }

    // TEST 4 : CANDIDAT peut consulter ses propres candidatures
    @Test
    @org.springframework.security.test.context.support.WithMockUser(roles = "CANDIDAT")
    void shouldAllowCandidateToGetMyCandidatures() throws Exception {

        when(candidatureService.getMyCandidatures())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/candidatures/mes-candidatures"))
                .andExpect(status().isOk());
    }

    // TEST 5 : RH ne peut pas consulter les candidatures personnelles du candidat
    @Test
    @org.springframework.security.test.context.support.WithMockUser(roles = "RH")
    void shouldRejectRHAccessToMyCandidatures() throws Exception {

        mockMvc.perform(get("/candidatures/mes-candidatures"))
                .andExpect(status().isForbidden());
    }
}
