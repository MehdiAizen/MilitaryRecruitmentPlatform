
package com.example.militaryrecruitmentplatform.unit.controller;

import com.example.militaryrecruitmentplatform.controller.StatsController;
import com.example.militaryrecruitmentplatform.dto.StatsResponse;
import com.example.militaryrecruitmentplatform.service.StatsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatsControllerTest {

    @Mock
    private StatsService statsService;

    @InjectMocks
    private StatsController statsController;

    @Test
    void shouldReturnDashboardStatsSuccessfully() {
        StatsResponse stats = mock(StatsResponse.class);

        when(statsService.getDashboardStats()).thenReturn(stats);

        ResponseEntity<StatsResponse> response =
                statsController.getDashboardStats();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(stats, response.getBody());
    }

    @Test
    void shouldCallStatsServiceOnce() {
        StatsResponse stats = mock(StatsResponse.class);
        when(statsService.getDashboardStats()).thenReturn(stats);

        statsController.getDashboardStats();

        verify(statsService, times(1)).getDashboardStats();
    }

    @Test
    void shouldReturnOkWhenServiceReturnsNull() {
        when(statsService.getDashboardStats()).thenReturn(null);

        ResponseEntity<StatsResponse> response =
                statsController.getDashboardStats();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }
}
