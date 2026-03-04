package com.bank.inputBack.client;

import com.bank.inputBack.client.entity.Client;
import com.bank.inputBack.client.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ClientUpdateIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @BeforeEach
    void setup() {
        clientRepository.deleteAll();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 1) shouldUpdateClient
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    void shouldUpdateClient() throws Exception {
        Client saved = clientRepository.save(Client.builder()
                .nom("Old")
                .prenom("Name")
                .cin("CIN_UPDATE_1")
                .telephone("11111111")
                .adresse("Tunis")
                .build());

        // Trigger @PrePersist by flushing through the save above
        String requestBody = """
                {
                  "nom": "New",
                  "prenom": "Updated",
                  "cin": "CIN_UPDATE_1",
                  "telephone": "99999999",
                  "adresse": "Sfax"
                }
                """;

        mockMvc.perform(put("/api/clients/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.nom").value("New"))
                .andExpect(jsonPath("$.prenom").value("Updated"))
                .andExpect(jsonPath("$.cin").value("CIN_UPDATE_1"))
                .andExpect(jsonPath("$.telephone").value("99999999"))
                .andExpect(jsonPath("$.adresse").value("Sfax"))
                .andExpect(jsonPath("$.dateCreation", notNullValue()));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2) shouldReturn404WhenClientNotFound
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    void shouldReturn404WhenClientNotFound() throws Exception {
        String requestBody = """
                {
                  "nom": "Ghost",
                  "prenom": "User",
                  "cin": "CIN_GHOST",
                  "telephone": "00000000",
                  "adresse": "Nowhere"
                }
                """;

        mockMvc.perform(put("/api/clients/{id}", 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message", notNullValue()))
                .andExpect(jsonPath("$.path", notNullValue()))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3) shouldReturn400WhenValidationFails
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    void shouldReturn400WhenValidationFails() throws Exception {
        Client saved = clientRepository.save(Client.builder()
                .nom("Valid")
                .prenom("Client")
                .cin("CIN_VALID_1")
                .telephone("22222222")
                .adresse("Sousse")
                .build());

        // Missing required fields → validation should fail
        String invalidBody = """
                {
                  "nom": "",
                  "prenom": "",
                  "cin": "",
                  "telephone": "",
                  "adresse": ""
                }
                """;

        mockMvc.perform(put("/api/clients/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4) shouldReturn409WhenCinAlreadyExists
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    void shouldReturn409WhenCinAlreadyExists() throws Exception {
        Client first = clientRepository.save(Client.builder()
                .nom("First")
                .prenom("Client")
                .cin("CIN_FIRST")
                .telephone("33333333")
                .adresse("Bizerte")
                .build());

        Client second = clientRepository.save(Client.builder()
                .nom("Second")
                .prenom("Client")
                .cin("CIN_SECOND")
                .telephone("44444444")
                .adresse("Nabeul")
                .build());

        // Try to update second client using the CIN that belongs to first
        String requestBody = String.format("""
                {
                  "nom": "Second",
                  "prenom": "Client",
                  "cin": "%s",
                  "telephone": "44444444",
                  "adresse": "Nabeul"
                }
                """, first.getCin());

        mockMvc.perform(put("/api/clients/{id}", second.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", notNullValue()))
                .andExpect(jsonPath("$.path", notNullValue()))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }
}
