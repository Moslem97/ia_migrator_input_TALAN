package com.bank.inputBack.auth.controller;

import com.bank.inputBack.auth.dto.LoginRequest;
import com.bank.inputBack.auth.repository.UserRepository;
import com.bank.inputBack.auth.service.jwt.UserService;
import com.bank.inputBack.auth.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Date;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoginController.class)
@AutoConfigureMockMvc(addFilters = false)
class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private LoginRequest loginRequest;
    private UserDetails userDetails;
    private com.bank.inputBack.auth.entity.User mockUser;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setEmail("jean.dupont@example.com");
        loginRequest.setPassword("password123");

        userDetails = new User(
                "jean.dupont@example.com",
                "hashedPassword123",
                Collections.emptyList()
        );

        mockUser = new com.bank.inputBack.auth.entity.User(
                1L,
                "Dupont",
                "Jean",
                "jean.dupont@example.com",
                "hashedPassword123",
                new Date()
        );
    }

    @Test
    @DisplayName("POST /login/p1 - doit retourner 200 OK avec un JWT quand les credentials sont valides")
    void login_shouldReturn200WithJwt_whenCredentialsAreValid() throws Exception {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
        when(userService.loadUserByUsername("jean.dupont@example.com")).thenReturn(userDetails);
        when(jwtUtil.generateToken("jean.dupont@example.com")).thenReturn("eyJhbGciOiJIUzI1NiJ9.testtoken");
        when(userRepository.findByEmail("jean.dupont@example.com")).thenReturn(Optional.of(mockUser));

        // Act & Assert
        mockMvc.perform(post("/login/p1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jwtToken").value("eyJhbGciOiJIUzI1NiJ9.testtoken"));
    }

    @Test
    @DisplayName("POST /login/p1 - doit retourner 401 UNAUTHORIZED quand les credentials sont invalides")
    void login_shouldReturn401_whenCredentialsAreInvalid() throws Exception {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // Act & Assert
        mockMvc.perform(post("/login/p1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());

        verify(userService, never()).loadUserByUsername(anyString());
        verify(jwtUtil, never()).generateToken(anyString());
    }

    @Test
    @DisplayName("POST /login/p1 - doit appeler generateToken avec l'email de l'utilisateur")
    void login_shouldCallGenerateToken_withUserEmail() throws Exception {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
        when(userService.loadUserByUsername("jean.dupont@example.com")).thenReturn(userDetails);
        when(jwtUtil.generateToken("jean.dupont@example.com")).thenReturn("generated.jwt.token");
        when(userRepository.findByEmail("jean.dupont@example.com")).thenReturn(Optional.of(mockUser));

        // Act
        mockMvc.perform(post("/login/p1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk());

        // Assert
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userService).loadUserByUsername("jean.dupont@example.com");
        verify(jwtUtil).generateToken("jean.dupont@example.com");
    }

    @Test
    @DisplayName("POST /login/p1 - doit retourner une réponse JSON avec le champ jwtToken")
    void login_shouldReturnJsonWithJwtTokenField() throws Exception {
        // Arrange
        String expectedToken = "header.payload.signature";
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
        when(userService.loadUserByUsername(anyString())).thenReturn(userDetails);
        when(jwtUtil.generateToken(anyString())).thenReturn(expectedToken);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(mockUser));

        // Act & Assert
        mockMvc.perform(post("/login/p1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.jwtToken").value(expectedToken));
    }
}
