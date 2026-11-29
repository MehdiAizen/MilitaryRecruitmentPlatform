
package com.example.militaryrecruitmentplatform.unit.controller;

import com.example.militaryrecruitmentplatform.controller.UserController;
import com.example.militaryrecruitmentplatform.dto.UserRequest;
import com.example.militaryrecruitmentplatform.dto.UserResponse;
import com.example.militaryrecruitmentplatform.model.Role;
import com.example.militaryrecruitmentplatform.service.UserService;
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
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void shouldReturnAllUsers() {
        List<UserResponse> users = List.of(mock(UserResponse.class));

        when(userService.getAllUsers()).thenReturn(users);

        ResponseEntity<List<UserResponse>> response =
                userController.getAllUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(users, response.getBody());
        verify(userService).getAllUsers();
    }

    @Test
    void shouldReturnUserById() {
        Long id = 1L;
        UserResponse user = mock(UserResponse.class);

        when(userService.getUserById(id)).thenReturn(user);

        ResponseEntity<UserResponse> response =
                userController.getUserById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(user, response.getBody());
        verify(userService).getUserById(id);
    }

    @Test
    void shouldCreateUserSuccessfully() {
        UserRequest request = mock(UserRequest.class);
        UserResponse user = mock(UserResponse.class);

        when(userService.createUser(request)).thenReturn(user);

        ResponseEntity<UserResponse> response =
                userController.createUser(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(user, response.getBody());
        verify(userService).createUser(request);
    }

    @Test
    void shouldUpdateUserSuccessfully() {
        Long id = 1L;
        UserRequest request = mock(UserRequest.class);
        UserResponse user = mock(UserResponse.class);

        when(userService.updateUser(id, request)).thenReturn(user);

        ResponseEntity<UserResponse> response =
                userController.updateUser(id, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(user, response.getBody());
        verify(userService).updateUser(id, request);
    }

    @Test
    void shouldDeleteUserSuccessfully() {
        Long id = 1L;

        ResponseEntity<Void> response =
                userController.deleteUser(id);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(userService).deleteUser(id);
    }

    @Test
    void shouldChangeUserRoleSuccessfully() {
        Long id = 1L;
        Role role = Role.values()[0];
        UserResponse user = mock(UserResponse.class);

        when(userService.changeRole(id, role)).thenReturn(user);

        ResponseEntity<UserResponse> response =
                userController.changeRole(id, role);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(user, response.getBody());
        verify(userService).changeRole(id, role);
    }

    @Test
    void shouldToggleUserStatusSuccessfully() {
        Long id = 1L;
        UserResponse user = mock(UserResponse.class);

        when(userService.toggleStatus(id)).thenReturn(user);

        ResponseEntity<UserResponse> response =
                userController.toggleStatus(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(user, response.getBody());
        verify(userService).toggleStatus(id);
    }
}
