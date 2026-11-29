
package com.example.militaryrecruitmentplatform.unit.controller;

import com.example.militaryrecruitmentplatform.controller.UniteController;
import com.example.militaryrecruitmentplatform.model.Unite;
import com.example.militaryrecruitmentplatform.repository.UniteRepository;
import com.example.militaryrecruitmentplatform.service.UniteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UniteControllerTest {

    @Mock
    private UniteService uniteService;

    @Mock
    private UniteRepository uniteRepository;

    @InjectMocks
    private UniteController uniteController;

    @Test
    void shouldReturnAllUnites() {
        List<Unite> unites = List.of(mock(Unite.class));
        when(uniteService.getAllUnites()).thenReturn(unites);

        ResponseEntity<List<Unite>> response =
                uniteController.getAllUnites();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(unites, response.getBody());
        verify(uniteService).getAllUnites();
    }

    @Test
    void shouldReturnUniteById() {
        Long id = 1L;
        Unite unite = mock(Unite.class);

        when(uniteService.getUniteById(id)).thenReturn(unite);

        ResponseEntity<Unite> response =
                uniteController.getUniteById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(unite, response.getBody());
        verify(uniteService).getUniteById(id);
    }

    @Test
    void shouldCreateUniteSuccessfully() {
        Unite unite = mock(Unite.class);

        when(uniteService.createUnite(unite)).thenReturn(unite);

        ResponseEntity<Unite> response =
                uniteController.createUnite(unite);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(unite, response.getBody());
        verify(uniteService).createUnite(unite);
    }

    @Test
    void shouldUpdateUniteSuccessfully() {
        Long id = 1L;
        Unite unite = mock(Unite.class);

        when(uniteService.updateUnite(id, unite)).thenReturn(unite);

        ResponseEntity<Unite> response =
                uniteController.updateUnite(id, unite);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(unite, response.getBody());
        verify(uniteService).updateUnite(id, unite);
    }

    @Test
    void shouldDeleteUniteSuccessfully() {
        Long id = 1L;

        ResponseEntity<Void> response =
                uniteController.deleteUnite(id);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(uniteService).deleteUnite(id);
    }

    @Test
    void shouldReturnSortedUniteNames() {
        Unite unite1 = mock(Unite.class);
        Unite unite2 = mock(Unite.class);
        Unite unite3 = mock(Unite.class);

        when(unite1.getNom()).thenReturn("Zaghouan");
        when(unite2.getNom()).thenReturn("Ariana");
        when(unite3.getNom()).thenReturn("Bizerte");

        when(uniteRepository.findAll())
                .thenReturn(List.of(unite1, unite2, unite3));

        ResponseEntity<List<String>> response =
                uniteController.getUniteNoms();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(
                List.of("Ariana", "Bizerte", "Zaghouan"),
                response.getBody()
        );

        verify(uniteRepository).findAll();
    }
}
