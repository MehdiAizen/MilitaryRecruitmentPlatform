
package com.example.militaryrecruitmentplatform.unit.dto;

import com.example.militaryrecruitmentplatform.dto.CandidatureSummaryDTO;
import com.example.militaryrecruitmentplatform.model.CandidatureStatut;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CandidatureSummaryDTOTest {

    @Test
    void shouldCreateAndSetAllFields() {
        LocalDateTime now = LocalDateTime.now();

        CandidatureSummaryDTO dto = new CandidatureSummaryDTO();
        dto.setId(1L);
        dto.setUniteChoisie("Unite A");
        dto.setStatut(CandidatureStatut.EN_ATTENTE);
        dto.setCreatedAt(now);

        assertEquals(1L, dto.getId());
        assertEquals("Unite A", dto.getUniteChoisie());
        assertEquals(CandidatureStatut.EN_ATTENTE, dto.getStatut());
        assertEquals(now, dto.getCreatedAt());
    }

    @Test
    void shouldAllowNullValues() {
        CandidatureSummaryDTO dto = new CandidatureSummaryDTO();

        assertNull(dto.getId());
        assertNull(dto.getUniteChoisie());
        assertNull(dto.getStatut());
        assertNull(dto.getCreatedAt());
    }

    @Test
    void shouldCompareEqualObjects() {
        LocalDateTime now = LocalDateTime.now();

        CandidatureSummaryDTO first = new CandidatureSummaryDTO();
        first.setId(1L);
        first.setUniteChoisie("Unite A");
        first.setStatut(CandidatureStatut.EN_ATTENTE);
        first.setCreatedAt(now);

        CandidatureSummaryDTO second = new CandidatureSummaryDTO();
        second.setId(1L);
        second.setUniteChoisie("Unite A");
        second.setStatut(CandidatureStatut.EN_ATTENTE);
        second.setCreatedAt(now);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldReturnDifferentObjectsWhenFieldsDiffer() {
        CandidatureSummaryDTO first = new CandidatureSummaryDTO();
        first.setId(1L);

        CandidatureSummaryDTO second = new CandidatureSummaryDTO();
        second.setId(2L);

        assertNotEquals(first, second);
    }

    @Test
    void shouldGenerateToString() {
        CandidatureSummaryDTO dto = new CandidatureSummaryDTO();
        dto.setId(1L);
        dto.setUniteChoisie("Unite A");

        assertTrue(dto.toString().contains("Unite A"));
        assertTrue(dto.toString().contains("1"));
    }
}
