package com.bank.inputBack.auth.service;

import com.bank.inputBack.auth.dto.SignupRequest;
import com.bank.inputBack.auth.entity.User;
import com.bank.inputBack.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private SignupRequest signupRequest;

    @BeforeEach
    void setUp() {
        signupRequest = new SignupRequest();
        signupRequest.setNom("Dupont");
        signupRequest.setPrenom("Jean");
        signupRequest.setEmail("jean.dupont@example.com");
        signupRequest.setPassword("password123");
        signupRequest.setDate_naissance(new Date());
    }

    @Test
    @DisplayName("createUser - doit créer un utilisateur avec succès quand l'email n'existe pas")
    void createUser_shouldReturnTrue_whenEmailDoesNotExist() {
        // Arrange
        when(userRepository.existsByEmail("jean.dupont@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword123");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        boolean result = authService.createUser(signupRequest);

        // Assert
        assertTrue(result);
        verify(userRepository).existsByEmail("jean.dupont@example.com");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("createUser - doit retourner false quand l'email existe déjà")
    void createUser_shouldReturnFalse_whenEmailAlreadyExists() {
        // Arrange
        when(userRepository.existsByEmail("jean.dupont@example.com")).thenReturn(true);

        // Act
        boolean result = authService.createUser(signupRequest);

        // Assert
        assertFalse(result);
        verify(userRepository).existsByEmail("jean.dupont@example.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("createUser - doit encoder le mot de passe avant de sauvegarder")
    void createUser_shouldEncodePassword_beforeSaving() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$encodedHash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        authService.createUser(signupRequest);

        // Assert
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals("$2a$10$encodedHash", savedUser.getPassword());
        assertEquals("Dupont", savedUser.getNom());
        assertEquals("Jean", savedUser.getPrenom());
        assertEquals("jean.dupont@example.com", savedUser.getEmail());
    }

    @Test
    @DisplayName("createUser - doit copier toutes les propriétés du SignupRequest vers User")
    void createUser_shouldCopyAllProperties_fromSignupRequest() {
        // Arrange
        Date birthDate = new Date();
        signupRequest.setDate_naissance(birthDate);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        authService.createUser(signupRequest);

        // Assert
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals("Dupont", savedUser.getNom());
        assertEquals("Jean", savedUser.getPrenom());
        assertEquals("jean.dupont@example.com", savedUser.getEmail());
        assertEquals(birthDate, savedUser.getDate_naissance());
    }
}
