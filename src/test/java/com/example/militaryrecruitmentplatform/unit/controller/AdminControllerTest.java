
package com.example.militaryrecruitmentplatform.unit.controller;

import com.example.militaryrecruitmentplatform.controller.AdminController;
import com.example.militaryrecruitmentplatform.dto.StatsResponse;
import com.example.militaryrecruitmentplatform.model.AuditLog;
import com.example.militaryrecruitmentplatform.service.AuditService;
import com.example.militaryrecruitmentplatform.service.CandidatureService;
import com.example.militaryrecruitmentplatform.service.StatsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private StatsService statsService;

    @Mock
    private AuditService auditService;

    @Mock
    private CandidatureService candidatureService;

    @InjectMocks
    private AdminController adminController;

    private StatsResponse stats;
    private Map<String, Long> statsByUnite;
    private List<AuditLog> recentLogs;

    @BeforeEach
    void setUp() {
        stats = new StatsResponse(100, 20, 15, 50, 15);

        statsByUnite = Map.of(
                "Tunis", 30L,
                "Sousse", 20L
        );

        recentLogs = List.of(
                AuditLog.builder()
                        .id(1L)
                        .eventType("LOGIN_SUCCESS")
                        .ipAddress("127.0.0.1")
                        .usernameAttempt("admin")
                        .details("Successful login")
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @Test
    void shouldReturnDashboardSuccessfully() {
        when(statsService.getDashboardStats()).thenReturn(stats);
        when(candidatureService.getStatistiquesByUnite()).thenReturn(statsByUnite);
        when(auditService.getRecentLogs(10)).thenReturn(recentLogs);

        ResponseEntity<Map<String, Object>> response =
                adminController.getDashboard(10);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals(stats, response.getBody().get("stats"));
        assertEquals(statsByUnite, response.getBody().get("statsByUnite"));
        assertEquals(recentLogs, response.getBody().get("recentLogs"));

        verify(statsService).getDashboardStats();
        verify(candidatureService).getStatistiquesByUnite();
        verify(auditService).getRecentLogs(10);
    }

    @Test
    void shouldUseProvidedLogLimit() {
        when(statsService.getDashboardStats()).thenReturn(stats);
        when(candidatureService.getStatistiquesByUnite()).thenReturn(statsByUnite);
        when(auditService.getRecentLogs(5)).thenReturn(recentLogs);

        ResponseEntity<Map<String, Object>> response =
                adminController.getDashboard(5);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(auditService).getRecentLogs(5);
    }

    @Test
    void shouldReturnEmptyLogsWhenNoRecentLogsExist() {
        when(statsService.getDashboardStats()).thenReturn(stats);
        when(candidatureService.getStatistiquesByUnite()).thenReturn(statsByUnite);
        when(auditService.getRecentLogs(10)).thenReturn(List.of());

        ResponseEntity<Map<String, Object>> response =
                adminController.getDashboard(10);

        assertNotNull(response.getBody());
        assertTrue(((List<?>) response.getBody().get("recentLogs")).isEmpty());
    }

    @Test
    void shouldReturnEmptyStatsByUniteWhenNoDataExists() {
        when(statsService.getDashboardStats()).thenReturn(stats);
        when(candidatureService.getStatistiquesByUnite()).thenReturn(Map.of());
        when(auditService.getRecentLogs(10)).thenReturn(recentLogs);

        ResponseEntity<Map<String, Object>> response =
                adminController.getDashboard(10);

        assertNotNull(response.getBody());
        assertTrue(((Map<?, ?>) response.getBody().get("statsByUnite")).isEmpty());
    }

    @Test
    void shouldCallAllServicesExactlyOnce() {
        when(statsService.getDashboardStats()).thenReturn(stats);
        when(candidatureService.getStatistiquesByUnite()).thenReturn(statsByUnite);
        when(auditService.getRecentLogs(10)).thenReturn(recentLogs);

        adminController.getDashboard(10);

        verify(statsService, times(1)).getDashboardStats();
        verify(candidatureService, times(1)).getStatistiquesByUnite();
        verify(auditService, times(1)).getRecentLogs(10);
        verifyNoMoreInteractions(statsService, candidatureService, auditService);
    }
}
