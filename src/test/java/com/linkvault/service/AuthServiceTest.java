package com.linkvault.service;

import com.linkvault.dto.AuthRequest;
import com.linkvault.dto.UserResponse;
import com.linkvault.entity.User;
import com.linkvault.enums.UserStatus;
import com.linkvault.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void signupNormalizesUsernameAndStoresEncodedPassword() {
        when(userRepository.existsByUsername("harshini")).thenReturn(false);
        when(passwordEncoder.encode("SecurePass123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(42L);
            savedUser.onCreate();
            return savedUser;
        });

        UserResponse response = authService.signup(new AuthRequest(" Harshini ", "SecurePass123"));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("harshini", userCaptor.getValue().getUsername());
        assertEquals("encoded-password", userCaptor.getValue().getPasswordHash());
        assertEquals(42L, response.getId());
        assertEquals("harshini", response.getUsername());
        assertEquals(UserStatus.ACTIVE, response.getStatus());
        assertNotNull(response.getCreatedAt());
    }

    @Test
    void signupRejectsAnExistingUsername() {
        when(userRepository.existsByUsername("harshini")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.signup(new AuthRequest("Harshini", "SecurePass123"))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void signinAcceptsNormalizedUsernameWithValidPassword() {
        User user = activeUser("encoded-password");
        when(userRepository.findByUsername("harshini")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("SecurePass123", "encoded-password")).thenReturn(true);

        UserResponse response = authService.signin(new AuthRequest(" HARSHINI ", "SecurePass123"));

        assertEquals(42L, response.getId());
        assertEquals("harshini", response.getUsername());
        assertEquals(UserStatus.ACTIVE, response.getStatus());
        verify(userRepository).findByUsername("harshini");
    }

    @Test
    void signinRejectsUnknownUsername() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.signin(new AuthRequest("Unknown", "SecurePass123"))
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void signinRejectsIncorrectPassword() {
        User user = activeUser("encoded-password");
        when(userRepository.findByUsername("harshini")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPass123", "encoded-password")).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.signin(new AuthRequest("harshini", "WrongPass123"))
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    @Test
    void signinRejectsBlockedAccountBeforeCheckingPassword() {
        User user = new User("harshini", "encoded-password", UserStatus.BLOCKED);
        when(userRepository.findByUsername("harshini")).thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.signin(new AuthRequest("harshini", "SecurePass123"))
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(passwordEncoder, never()).matches(any(), any());
    }

    private User activeUser(String passwordHash) {
        User user = new User("harshini", passwordHash, UserStatus.ACTIVE);
        user.setId(42L);
        user.onCreate();
        return user;
    }
}
