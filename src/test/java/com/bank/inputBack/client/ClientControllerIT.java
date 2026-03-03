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
@AutoConfigureMockMvc(addFilters = false) // ✅ évite toute interférence Security/JWT dans les tests
@ActiveProfiles("test")
class ClientControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @BeforeEach
    void setup() {
        clientRepository.deleteAll();
    }

    @Test
    void should_return_200_and_empty_list_when_no_clients() throws Exception {
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void should_return_200_and_list_of_clients() throws Exception {
        clientRepository.save(Client.builder()
                .nom("Doe")
                .prenom("John")
                .cin("CIN001")
                .telephone("12345678")
                .adresse("Tunis")
                .build());

        clientRepository.save(Client.builder()
                .nom("Smith")
                .prenom("Anna")
                .cin("CIN002")
                .telephone("87654321")
                .adresse("Sfax")
                .build());

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", notNullValue()))
                .andExpect(jsonPath("$[0].cin", notNullValue()))
                .andExpect(jsonPath("$[0].dateCreation", notNullValue()));
    }
}