
package com.example.militaryrecruitmentplatform.unit.dto;

import com.example.militaryrecruitmentplatform.dto.LoginResponse;
import com.example.militaryrecruitmentplatform.model.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginResponseTest {

    @Test
    void shouldCreateResponseWithDefaultBearerTokenType() {
        LoginResponse response = new LoginResponse(
                "jwt-token", 1L, "user@example.com",
                "Ben Ali", "Ahmed", Role.CANDIDAT
        );

        assertEquals("Bearer", response.getTokenType());
        assertEquals("jwt-token", response.getToken());
        assertEquals(1L, response.getId());
        assertEquals("user@example.com", response.getEmail());
        assertEquals("Ben Ali", response.getNom());
        assertEquals("Ahmed", response.getPrenom());
        assertEquals(Role.CANDIDAT, response.getRole());
    }

    @Test
    void shouldCreateResponseWithCustomTokenType() {
        LoginResponse response = new LoginResponse(
                "jwt-token", "Custom", 1L, "user@example.com",
                "Ben Ali", "Ahmed", Role.CANDIDAT
        );

        assertEquals("Custom", response.getTokenType());
    }

    @Test
    void shouldReturnFullName() {
        LoginResponse response = new LoginResponse(
                "jwt-token", 1L, "user@example.com",
                "Ben Ali", "Ahmed", Role.CANDIDAT
        );

        assertEquals("Ahmed Ben Ali", response.getFullName());
    }

    @Test
    void shouldReturnAuthorizationHeader() {
        LoginResponse response = new LoginResponse(
                "jwt-token", 1L, "user@example.com",
                "Ben Ali", "Ahmed", Role.CANDIDAT
        );

        assertEquals("Bearer jwt-token", response.getAuthorizationHeader());
    }

    @Test
    void shouldProtectTokenInToString() {
        LoginResponse response = new LoginResponse(
                "secret-jwt-token", 1L, "user@example.com",
                "Ben Ali", "Ahmed", Role.CANDIDAT
        );

        String result = response.toString();

        assertTrue(result.contains("[PROTECTED]"));
        assertFalse(result.contains("secret-jwt-token"));
    }

    @Test
    void shouldIncludeUserInformationInToString() {
        LoginResponse response = new LoginResponse(
                "jwt-token", 1L, "user@example.com",
                "Ben Ali", "Ahmed", Role.CANDIDAT
        );

        String result = response.toString();

        assertTrue(result.contains("user@example.com"));
        assertTrue(result.contains("Ahmed"));
        assertTrue(result.contains("Ben Ali"));
    }
}
