package com.bank.inputBack.auth.controller;

import com.bank.inputBack.auth.dto.SignupRequest;
import com.bank.inputBack.auth.service.AuthService;
import com.bank.inputBack.auth.service.jwt.UserService;
import com.bank.inputBack.auth.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SignupController.class)
@AutoConfigureMockMvc(addFilters = false) // désactiver les filtres de sécurité pour les tests
class SignupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private SignupRequest createSignupRequest() {
        SignupRequest request = new SignupRequest();
        request.setNom("Dupont");
        request.setPrenom("Jean");
        request.setEmail("jean.dupont@example.com");
        request.setPassword("password123");
        request.setDate_naissance(new Date());
        return request;
    }

    @Test
    @DisplayName("POST /signup/p1 - doit retourner 201 CREATED quand l'inscription réussit")
    void signUp_shouldReturn201_whenUserCreatedSuccessfully() throws Exception {
        // Arrange
        when(authService.createUser(any(SignupRequest.class))).thenReturn(true);

        // Act & Assert
        mockMvc.perform(post("/signup/p1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createSignupRequest())))
                .andExpect(status().isCreated())
                .andExpect(content().string("user created"));
    }

    @Test
    @DisplayName("POST /signup/p1 - doit retourner 400 BAD_REQUEST quand l'inscription échoue")
    void signUp_shouldReturn400_whenUserCreationFails() throws Exception {
        // Arrange
        when(authService.createUser(any(SignupRequest.class))).thenReturn(false);

        // Act & Assert
        mockMvc.perform(post("/signup/p1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createSignupRequest())))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("user not created"));
    }

    @Test
    @DisplayName("POST /signup/p1 - doit accepter un body JSON valide")
    void signUp_shouldAcceptValidJsonBody() throws Exception {
        // Arrange
        when(authService.createUser(any(SignupRequest.class))).thenReturn(true);
        String jsonBody = """
                {
                    "nom": "Martin",
                    "prenom": "Sophie",
                    "email": "sophie.martin@example.com",
                    "password": "securePass456",
                    "date_naissance": "1995-06-15"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/signup/p1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(content().string("user created"));
    }
}
