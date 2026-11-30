
package com.example.militaryrecruitmentplatform.unit.controller;

import com.example.militaryrecruitmentplatform.controller.AuthController;
import com.example.militaryrecruitmentplatform.dto.*;
import com.example.militaryrecruitmentplatform.model.Role;
import com.example.militaryrecruitmentplatform.security.JwtTokenProvider;
import com.example.militaryrecruitmentplatform.service.AuthService;
import com.example.militaryrecruitmentplatform.service.MfaService;
import com.example.militaryrecruitmentplatform.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private MfaService mfaService;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private UserService userService;

    @Mock
    private HttpServletRequest httpRequest;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@test.com", null
                )
        );
    }

    @Test
    void shouldLoginSuccessfully() {
        LoginRequest request = new LoginRequest();
        LoginResponse expected = mock(LoginResponse.class);

        when(authService.login(request, httpRequest)).thenReturn(expected);

        ResponseEntity<LoginResponse> response =
                authController.login(request, httpRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());

        verify(authService).login(request, httpRequest);
    }

    @Test
    void shouldRegisterSuccessfully() {
        RegisterDTO dto = new RegisterDTO();
        dto.setEmail("candidate@test.com");
        dto.setPassword("Password123");
        dto.setNom("Ben Ali");
        dto.setPrenom("Ahmed");

        UserResponse created = UserResponse.builder()
                .email("candidate@test.com")
                .build();

        when(userService.createUser(any(UserRequest.class)))
                .thenReturn(created);

        ResponseEntity<?> response = authController.register(dto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("candidate@test.com", body.get("email"));
        assertTrue(body.containsKey("message"));

        verify(userService).createUser(argThat(userRequest ->
                userRequest.getEmail().equals("candidate@test.com")
                        && userRequest.getRole() == Role.CANDIDAT
        ));
    }

    @Test
    void shouldReturnConflictWhenRegistrationFails() {
        RegisterDTO dto = new RegisterDTO();
        dto.setEmail("existing@test.com");
        dto.setPassword("Password123");
        dto.setNom("Ben Ali");
        dto.setPrenom("Ahmed");

        when(userService.createUser(any(UserRequest.class)))
                .thenThrow(new RuntimeException("Email already exists"));

        ResponseEntity<?> response = authController.register(dto);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());

        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("Email already exists", body.get("message"));
    }

    @Test
    void shouldLogoutSuccessfully() {
        ResponseEntity<Void> response = authController.logout();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void shouldRejectRefreshWhenTokenIsMissing() {
        ResponseEntity<?> response =
                authController.refresh(Map.of());

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(jwtTokenProvider);
    }

    @Test
    void shouldRejectRefreshWhenTokenIsBlank() {
        ResponseEntity<?> response =
                authController.refresh(Map.of("token", "  "));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(jwtTokenProvider);
    }

    @Test
    void shouldRejectRefreshWhenTokenIsInvalid() {
        when(jwtTokenProvider.validateTokenAllowExpired("invalid"))
                .thenReturn(false);

        ResponseEntity<?> response =
                authController.refresh(Map.of("token", "invalid"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(jwtTokenProvider).validateTokenAllowExpired("invalid");
        verify(jwtTokenProvider, never()).generateTokenFromUsername(any());
    }

    @Test
    void shouldRejectRefreshWhenUsernameIsNull() {
        when(jwtTokenProvider.validateTokenAllowExpired("valid"))
                .thenReturn(true);
        when(jwtTokenProvider.getUsernameFromJWT("valid"))
                .thenReturn(null);

        ResponseEntity<?> response =
                authController.refresh(Map.of("token", "valid"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(jwtTokenProvider, never()).revokeToken(any());
    }

    @Test
    void shouldRefreshTokenSuccessfully() {
        when(jwtTokenProvider.validateTokenAllowExpired("old-token"))
                .thenReturn(true);
        when(jwtTokenProvider.getUsernameFromJWT("old-token"))
                .thenReturn("admin@test.com");
        when(jwtTokenProvider.generateTokenFromUsername("admin@test.com"))
                .thenReturn("new-token");

        ResponseEntity<?> response =
                authController.refresh(Map.of("token", "old-token"));

        assertEquals(HttpStatus.OK, response.getStatusCode());

        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("new-token", body.get("token"));

        verify(jwtTokenProvider).revokeToken("old-token");
        verify(jwtTokenProvider).generateTokenFromUsername("admin@test.com");
    }

    @Test
    void shouldSetupMfaSuccessfully() {
        MfaService.MfaSetupDetails details =
                new MfaService.MfaSetupDetails("secret", "qr-url");

        when(mfaService.generateSecret("admin@test.com"))
                .thenReturn(details);

        ResponseEntity<MfaService.MfaSetupDetails> response =
                authController.setupMfa();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(details, response.getBody());
        verify(mfaService).generateSecret("admin@test.com");
    }

    @Test
    void shouldEnableMfaWhenCodeIsValid() {
        when(mfaService.enableMfa("admin@test.com", 123456))
                .thenReturn(true);

        ResponseEntity<String> response =
                authController.verifyAndEnableMfa(123456);

        assertEquals(HttpStatus.OK, response.getStatusCode());
assertEquals("MFA activ\u00E9 avec succ\u00E8s !", response.getBody());    }

    @Test
    void shouldRejectMfaWhenCodeIsInvalid() {
        when(mfaService.enableMfa("admin@test.com", 123456))
                .thenReturn(false);

        ResponseEntity<String> response =
                authController.verifyAndEnableMfa(123456);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Code invalide.", response.getBody());
    }
}
