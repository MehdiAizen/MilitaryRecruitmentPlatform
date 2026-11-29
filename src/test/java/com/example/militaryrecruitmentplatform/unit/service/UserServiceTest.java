
package com.example.militaryrecruitmentplatform.unit.service;

import com.example.militaryrecruitmentplatform.dto.UserRequest;
import com.example.militaryrecruitmentplatform.dto.UserResponse;
import com.example.militaryrecruitmentplatform.model.Role;
import com.example.militaryrecruitmentplatform.model.User;
import com.example.militaryrecruitmentplatform.repository.UserRepository;
import com.example.militaryrecruitmentplatform.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserRequest request;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("user@test.tn");
        user.setNom("Ben Ali");
        user.setPrenom("Ahmed");
        user.setRole(Role.CANDIDAT);
        user.setIsActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setPasswordHash("encodedPassword");

        request = UserRequest.builder()
                .email("user@test.tn")
                .password("Password123!")
                .nom("Ben Ali")
                .prenom("Ahmed")
                .role(Role.CANDIDAT)
                .build();
    }

    @Test
    void shouldGetAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserResponse> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("user@test.tn", result.get(0).getEmail());
        assertEquals(Role.CANDIDAT, result.get(0).getRole());

        verify(userRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoUsersExist() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<UserResponse> result = userService.getAllUsers();

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldGetUserById() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse result = userService.getUserById(1L);

        assertEquals(1L, result.getId());
        assertEquals("user@test.tn", result.getEmail());
        assertEquals("Ahmed", result.getPrenom());
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundById() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> userService.getUserById(99L)
        );
    }

    @Test
    void shouldCreateUserSuccessfully() {
        when(userRepository.existsByEmail(request.getEmail()))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123!"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User saved = invocation.getArgument(0);
                    saved.setId(2L);
                    return saved;
                });

        UserResponse result = userService.createUser(request);

        assertEquals(2L, result.getId());
        assertEquals("user@test.tn", result.getEmail());
        assertEquals("Ben Ali", result.getNom());
        assertEquals(Role.CANDIDAT, result.getRole());
        assertTrue(result.getIsActive());

        verify(passwordEncoder).encode("Password123!");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldRejectUserCreationWhenPasswordIsNull() {
        request.setPassword(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectUserCreationWhenPasswordIsBlank() {
        request.setPassword("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectUserCreationWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail(request.getEmail()))
                .thenReturn(true);

        assertThrows(
                RuntimeException.class,
                () -> userService.createUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void shouldUpdateUserSuccessfully() {
        request.setEmail("new@test.tn");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("new@test.tn")).thenReturn(false);
        when(passwordEncoder.encode("Password123!"))
                .thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse result = userService.updateUser(1L, request);

        assertEquals("new@test.tn", result.getEmail());
        assertEquals("Ben Ali", result.getNom());
        assertEquals("newEncodedPassword", user.getPasswordHash());

        verify(passwordEncoder).encode("Password123!");
        verify(userRepository).save(user);
    }

    @Test
    void shouldUpdateUserWithoutChangingPassword() {
        request.setPassword(null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse result = userService.updateUser(1L, request);

        assertEquals("user@test.tn", result.getEmail());
        assertEquals("encodedPassword", user.getPasswordHash());

        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void shouldRejectUpdateWhenNewEmailAlreadyExists() {
        request.setEmail("existing@test.tn");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("existing@test.tn"))
                .thenReturn(true);

        assertThrows(
                RuntimeException.class,
                () -> userService.updateUser(1L, request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingUnknownUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> userService.updateUser(99L, request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldDeleteUserSuccessfully() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).delete(user);
    }

    @Test
    void shouldChangeUserRoleSuccessfully() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse result = userService.changeRole(1L, Role.COMMANDANT);

        assertEquals(Role.COMMANDANT, result.getRole());
        verify(userRepository).save(user);
    }

    @Test
    void shouldToggleUserStatusSuccessfully() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse result = userService.toggleStatus(1L);

        assertFalse(result.getIsActive());
        assertFalse(user.getIsActive());

        verify(userRepository).save(user);
    }
}
