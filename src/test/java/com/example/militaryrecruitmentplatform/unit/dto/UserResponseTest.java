
package com.example.militaryrecruitmentplatform.unit.dto;

import com.example.militaryrecruitmentplatform.dto.UserResponse;
import com.example.militaryrecruitmentplatform.model.Role;
import com.example.militaryrecruitmentplatform.model.User;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserResponseTest {

    private final ObjectMapper objectMapper = new ObjectMapper()
        .registerModule(new JavaTimeModule());

    private User createUser() {
        return User.builder()
                .id(1L)
                .email("user@example.com")
                .passwordHash("secret-password-hash")
                .nom("Ben Ali")
                .prenom("Ahmed")
                .role(Role.CANDIDAT)
                .isActive(true)
                .lastLogin(LocalDateTime.of(2026, 11, 29, 10, 30))
                .createdAt(LocalDateTime.of(2026, 1, 15, 8, 0))
                .mfaSecret("secret-mfa")
                .build();
    }

    @Test
    void shouldReturnFullName() {
        UserResponse response = UserResponse.builder()
                .prenom("Ahmed")
                .nom("Ben Ali")
                .build();

        assertEquals("Ahmed Ben Ali", response.getFullName());
    }

    @Test
    void shouldHandleNullNamesInFullName() {
        UserResponse response = UserResponse.builder().build();

        assertEquals(" ", response.getFullName());
    }

    @Test
    void shouldReturnInitialsInUpperCase() {
        UserResponse response = UserResponse.builder()
                .prenom("ahmed")
                .nom("ben ali")
                .build();

        assertEquals("AB", response.getInitials());
    }

    @Test
    void shouldHandleMissingNamesInInitials() {
        UserResponse response = UserResponse.builder()
                .prenom("ahmed")
                .build();

        assertEquals("A", response.getInitials());
    }

    @Test
    void shouldReturnEmptyInitialsWhenNamesAreNull() {
        UserResponse response = UserResponse.builder().build();

        assertEquals("", response.getInitials());
    }

    @Test
    void shouldFormatLastLoginDate() {
        UserResponse response = UserResponse.builder()
                .lastLogin(LocalDateTime.of(2026, 11, 29, 10, 30))
                .build();

        assertEquals("29/11/2026 10:30", response.getFormattedLastLogin());
    }

    @Test
    void shouldReturnNeverConnectedWhenLastLoginIsNull() {
        UserResponse response = UserResponse.builder().build();

        assertEquals("Jamais connecté", response.getFormattedLastLogin());
    }

    @Test
    void shouldFormatCreatedAtDate() {
        UserResponse response = UserResponse.builder()
                .createdAt(LocalDateTime.of(2026, 1, 15, 8, 0))
                .build();

        assertEquals("15/01/2026 08:00", response.getFormattedCreatedAt());
    }

    @Test
    void shouldReturnEmptyStringWhenCreatedAtIsNull() {
        UserResponse response = UserResponse.builder().build();

        assertEquals("", response.getFormattedCreatedAt());
    }

    @Test
    void shouldConvertEntityToFullResponse() {
        User user = createUser();

        UserResponse response = UserResponse.fromEntity(user);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("user@example.com", response.getEmail());
        assertEquals("Ben Ali", response.getNom());
        assertEquals("Ahmed", response.getPrenom());
        assertEquals(Role.CANDIDAT, response.getRole());
        assertTrue(response.getIsActive());
        assertEquals(user.getLastLogin(), response.getLastLogin());
        assertEquals(user.getCreatedAt(), response.getCreatedAt());
    }

    @Test
    void shouldReturnNullWhenConvertingNullEntity() {
        assertNull(UserResponse.fromEntity(null));
    }

    @Test
    void shouldConvertEntityToLimitedResponse() {
        User user = createUser();

        UserResponse response = UserResponse.fromEntityLimited(user);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Ben Ali", response.getNom());
        assertEquals("Ahmed", response.getPrenom());
        assertEquals(Role.CANDIDAT, response.getRole());
        assertTrue(response.getIsActive());

        assertNull(response.getEmail());
        assertNull(response.getLastLogin());
        assertNull(response.getCreatedAt());
    }

    @Test
    void shouldReturnNullWhenConvertingNullEntityToLimitedResponse() {
        assertNull(UserResponse.fromEntityLimited(null));
    }

    @Test
    void shouldExcludeNullFieldsFromJson() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(1L)
                .nom("Ben Ali")
                .build();

        String json = objectMapper.writeValueAsString(response);
        JsonNode node = objectMapper.readTree(json);

        assertTrue(node.has("id"));
        assertTrue(node.has("nom"));
        assertFalse(node.has("email"));
        assertFalse(node.has("prenom"));
        assertFalse(node.has("role"));
    }

    @Test
    void shouldFormatDatesDuringJsonSerialization() throws Exception {
        UserResponse response = UserResponse.builder()
                .lastLogin(LocalDateTime.of(2026, 11, 29, 10, 30))
                .createdAt(LocalDateTime.of(2026, 1, 15, 8, 0))
                .build();

        String json = objectMapper.writeValueAsString(response);
        JsonNode node = objectMapper.readTree(json);

        assertEquals("29/11/2026 10:30", node.get("lastLogin").asText());
        assertEquals("15/01/2026 08:00", node.get("createdAt").asText());
    }

    @Test
    void shouldNotExposePasswordOrMfaSecret() throws Exception {
        UserResponse response = UserResponse.fromEntity(createUser());

        String json = objectMapper.writeValueAsString(response);

        assertFalse(json.contains("secret-password-hash"));
        assertFalse(json.contains("secret-mfa"));
        assertFalse(json.contains("passwordHash"));
        assertFalse(json.contains("mfaSecret"));
    }
}
