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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ClientCreateIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @BeforeEach
    void setup() {
        clientRepository.deleteAll();
    }

    @Test
    void whenValidRequest_thenReturns201AndCreatedClient() throws Exception {
        String requestBody = """
                {
                  "nom": "Doe",
                  "prenom": "John",
                  "cin": "CIN1001",
                  "telephone": "12345678",
                  "adresse": "Tunis"
                }
                """;

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.cin").value("CIN1001"))
                .andExpect(jsonPath("$.dateCreation", notNullValue()));
    }

    @Test
    void whenDuplicateCin_thenReturns409WithApiError() throws Exception {
        clientRepository.save(Client.builder()
                .nom("Existing")
                .prenom("Client")
                .cin("CIN-DUP")
                .telephone("11111111")
                .adresse("Sousse")
                .build());

        String requestBody = """
                {
                  "nom": "Another",
                  "prenom": "User",
                  "cin": "CIN-DUP",
                  "telephone": "22222222",
                  "adresse": "Sfax"
                }
                """;

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("already exists")))
                .andExpect(jsonPath("$.path").value("/api/clients"));
    }

    @Test
    void whenCinIsEmpty_thenReturns400WithApiError() throws Exception {
        String requestBody = """
                {
                  "nom": "Doe",
                  "prenom": "John",
                  "cin": "",
                  "telephone": "12345678",
                  "adresse": "Tunis"
                }
                """;

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", notNullValue()))
                .andExpect(jsonPath("$.path").value("/api/clients"));
    }
}
