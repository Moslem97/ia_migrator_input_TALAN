package com.bank.inputBack.client;

import com.bank.inputBack.client.entity.Client;
import com.bank.inputBack.client.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ClientSearchCinIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @BeforeEach
    void setup() {
        clientRepository.deleteAll();
    }

    @Test
    void shouldReturn200_whenClientExistsByCin() throws Exception {
        clientRepository.save(Client.builder()
                .nom("Doe")
                .prenom("John")
                .cin("CIN001")
                .telephone("12345678")
                .adresse("Tunis")
                .build());

        mockMvc.perform(get("/api/clients/recherche").param("cin", "CIN001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cin", is("CIN001")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.dateCreation", notNullValue()));
    }

    @Test
    void shouldReturn404_whenClientNotFoundByCin() throws Exception {
        mockMvc.perform(get("/api/clients/recherche").param("cin", "UNKNOWN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsStringIgnoringCase("not found")))
                .andExpect(jsonPath("$.path", is("/api/clients/recherche")));
    }

    @Test
    void shouldReturn400_whenCinMissingOrBlank() throws Exception {
        // Missing cin param entirely
        mockMvc.perform(get("/api/clients/recherche"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.path", is("/api/clients/recherche")));

        // Blank cin param
        mockMvc.perform(get("/api/clients/recherche").param("cin", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.path", is("/api/clients/recherche")));
    }
}
