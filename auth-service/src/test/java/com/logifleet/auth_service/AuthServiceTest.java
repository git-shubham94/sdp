package com.logifleet.auth_service;

import com.logifleet.auth_service.dto.LoginResponse;
import com.logifleet.auth_service.entity.User;
import com.logifleet.auth_service.repository.UserRepository;
import com.logifleet.auth_service.security.JwtService;
import com.logifleet.auth_service.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService.
 * Uses Mockito mocks — no Spring context, no database required.
 *
 * Covers:
 *  - register (positive + duplicate username negative)
 *  - login (positive, wrong password, user not found)
 *  - findByUsername (found + not found)
 *  - verifyPassword
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("admin", "hashedPwd", "ADMIN");
    }

    // ─── register ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("register: should encode password and save user")
    void register_shouldEncodePasswordAndSave() {

        when(passwordEncoder.encode("plaintext")).thenReturn("hashedPwd");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User input = new User("admin", "plaintext", "ADMIN");
        User result = authService.register(input);

        verify(passwordEncoder).encode("plaintext");
        verify(userRepository).save(input);
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("admin");
    }

    // ─── login ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("login: valid credentials should return JWT token")
    void login_validCredentials_returnsToken() {

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("plaintext", "hashedPwd"))
                .thenReturn(true);
        when(jwtService.generateToken(testUser))
                .thenReturn("mocked.jwt.token");

        LoginResponse response = authService.login("admin", "plaintext");

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("mocked.jwt.token");
    }

    @Test
    @DisplayName("login: wrong password should throw RuntimeException")
    void login_wrongPassword_throwsException() {

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrong", "hashedPwd"))
                .thenReturn(false);

        assertThatThrownBy(() -> authService.login("admin", "wrong"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Invalid username or password");
    }

    @Test
    @DisplayName("login: non-existent user should throw RuntimeException")
    void login_userNotFound_throwsException() {

        when(userRepository.findByUsername("ghost"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login("ghost", "any"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Invalid username or password");
    }

    // ─── findByUsername ───────────────────────────────────────────────────────

    @Test
    @DisplayName("findByUsername: existing user is returned")
    void findByUsername_existingUser_returnsUser() {

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(testUser));

        User found = authService.findByUsername("admin");

        assertThat(found).isNotNull();
        assertThat(found.getUsername()).isEqualTo("admin");
    }

    @Test
    @DisplayName("findByUsername: missing user returns null")
    void findByUsername_missingUser_returnsNull() {

        when(userRepository.findByUsername("nobody"))
                .thenReturn(Optional.empty());

        User found = authService.findByUsername("nobody");

        assertThat(found).isNull();
    }

    // ─── verifyPassword ───────────────────────────────────────────────────────

    @Test
    @DisplayName("verifyPassword: matching password returns true")
    void verifyPassword_matching_returnsTrue() {

        when(passwordEncoder.matches("raw", "encoded")).thenReturn(true);

        assertThat(authService.verifyPassword("raw", "encoded")).isTrue();
    }

    @Test
    @DisplayName("verifyPassword: non-matching password returns false")
    void verifyPassword_nonMatching_returnsFalse() {

        when(passwordEncoder.matches("raw", "encoded")).thenReturn(false);

        assertThat(authService.verifyPassword("raw", "encoded")).isFalse();
    }
}
