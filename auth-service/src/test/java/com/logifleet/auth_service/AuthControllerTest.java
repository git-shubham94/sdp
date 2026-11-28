
package com.logifleet.auth_service;

import com.logifleet.auth_service.controller.AuthController;
import com.logifleet.auth_service.dto.LoginRequest;
import com.logifleet.auth_service.dto.LoginResponse;
import com.logifleet.auth_service.dto.UserResponse;
import com.logifleet.auth_service.entity.User;
import com.logifleet.auth_service.service.AuthService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    // POST /api/auth/register

    @Test
    @DisplayName("Register user successfully")
    void testRegister_Success() {

        User input = new User();
        input.setUsername("dispatcher1");
        input.setPassword("pass123");
        input.setRole("DISPATCHER");

        User saved = new User();
        saved.setUsername("dispatcher1");
        saved.setRole("DISPATCHER");

        when(authService.register(any(User.class))).thenReturn(saved);

        ResponseEntity<?> response = authController.register(input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(UserResponse.class);

        UserResponse body = (UserResponse) response.getBody();

        assertThat(body.getUsername()).isEqualTo("dispatcher1");
        assertThat(body.getRole()).isEqualTo("DISPATCHER");
    }

    @Test
    @DisplayName("Registration fails for duplicate username")
    void testRegister_DuplicateUsername() {

        User input = new User();
        input.setUsername("admin");
        input.setPassword("pass123");
        input.setRole("ADMIN");

        when(authService.register(any(User.class)))
                .thenThrow(new RuntimeException("Username already exists"));

        ResponseEntity<?> response = authController.register(input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Username already exists");
    }

    // POST /api/auth/login

    @Test
    @DisplayName("Login succeeds with valid credentials")
    void testLogin_Success() {

        LoginRequest req = new LoginRequest();
        req.setUsername("admin");
        req.setPassword("admin123");

        LoginResponse res = new LoginResponse();
        res.setToken("eyJhbGciOiJIUzI1NiJ9.testTokenMock");
        res.setUsername("admin");
        res.setRole("ADMIN");

        when(authService.login("admin", "admin123")).thenReturn(res);

        ResponseEntity<?> response = authController.login(req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(LoginResponse.class);

        LoginResponse body = (LoginResponse) response.getBody();

        assertThat(body.getToken())
                .isEqualTo("eyJhbGciOiJIUzI1NiJ9.testTokenMock");
        assertThat(body.getUsername()).isEqualTo("admin");
        assertThat(body.getRole()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("Login fails with invalid credentials")
    void testLogin_InvalidCredentials() {

        LoginRequest req = new LoginRequest();
        req.setUsername("admin");
        req.setPassword("wrongpassword");

        when(authService.login("admin", "wrongpassword"))
                .thenThrow(new RuntimeException("Invalid credentials"));

        ResponseEntity<?> response = authController.login(req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isEqualTo("Invalid credentials");
    }

    // GET /api/auth/user/{username}

    @Test
    @DisplayName("Get user successfully without exposing password")
    void testGetUser_Success() {

        User user = new User();
        user.setUsername("driver1");
        user.setPassword("secretPasswordHash");
        user.setRole("DRIVER");

        when(authService.findByUsername("driver1")).thenReturn(user);

        ResponseEntity<?> response = authController.getUser("driver1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(UserResponse.class);

        UserResponse body = (UserResponse) response.getBody();

        assertThat(body.getUsername()).isEqualTo("driver1");
        assertThat(body.getRole()).isEqualTo("DRIVER");
    }

    @Test
    @DisplayName("Get user returns 404 when user does not exist")
    void testGetUser_NotFound() {

        when(authService.findByUsername("unknownUser")).thenReturn(null);

        ResponseEntity<?> response = authController.getUser("unknownUser");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }
}
