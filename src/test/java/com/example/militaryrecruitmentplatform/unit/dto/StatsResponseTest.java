
package com.example.militaryrecruitmentplatform.unit.dto;

import com.example.militaryrecruitmentplatform.dto.StatsResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StatsResponseTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldCreateResponseWithDefaultValues() {
        StatsResponse response = new StatsResponse();

        assertEquals(0L, response.getTotal());
        assertEquals(0L, response.getEnAttente());
        assertEquals(0L, response.getEnExamen());
        assertEquals(0L, response.getValidees());
        assertEquals(0L, response.getRejetees());
    }

    @Test
    void shouldCreateResponseUsingAllArgsConstructor() {
        StatsResponse response = new StatsResponse(100L, 20L, 15L, 50L, 15L);

        assertEquals(100L, response.getTotal());
        assertEquals(20L, response.getEnAttente());
        assertEquals(15L, response.getEnExamen());
        assertEquals(50L, response.getValidees());
        assertEquals(15L, response.getRejetees());
    }

    @Test
    void shouldUpdateValuesUsingSetters() {
        StatsResponse response = new StatsResponse();

        response.setTotal(80L);
        response.setEnAttente(10L);
        response.setEnExamen(20L);
        response.setValidees(40L);
        response.setRejetees(10L);

        assertEquals(80L, response.getTotal());
        assertEquals(10L, response.getEnAttente());
        assertEquals(20L, response.getEnExamen());
        assertEquals(40L, response.getValidees());
        assertEquals(10L, response.getRejetees());
    }

    @Test
    void shouldCreateResponseUsingBuilder() {
        StatsResponse response = StatsResponse.builder()
                .total(50L)
                .enAttente(10L)
                .enExamen(5L)
                .validees(30L)
                .rejetees(5L)
                .build();

        assertEquals(50L, response.getTotal());
        assertEquals(10L, response.getEnAttente());
        assertEquals(5L, response.getEnExamen());
        assertEquals(30L, response.getValidees());
        assertEquals(5L, response.getRejetees());
    }

    @Test
    void shouldSerializeUsingCustomJsonPropertyNames() throws Exception {
        StatsResponse response = new StatsResponse(100L, 20L, 15L, 50L, 15L);

        String json = objectMapper.writeValueAsString(response);
        JsonNode node = objectMapper.readTree(json);

        assertEquals(100L, node.get("total").asLong());
        assertEquals(20L, node.get("en_attente").asLong());
        assertEquals(15L, node.get("en_examen").asLong());
        assertEquals(50L, node.get("validees").asLong());
        assertEquals(15L, node.get("rejetees").asLong());

        assertFalse(node.has("enAttente"));
        assertFalse(node.has("enExamen"));
    }

    @Test
    void shouldSupportEqualityAndHashCode() {
        StatsResponse first = new StatsResponse(100L, 20L, 15L, 50L, 15L);
        StatsResponse second = new StatsResponse(100L, 20L, 15L, 50L, 15L);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
