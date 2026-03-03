package com.bank.inputBack.client;

import com.bank.inputBack.client.entity.Client;
import com.bank.inputBack.client.repository.ClientRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class ClientRepositoryTest {

    @Autowired
    private ClientRepository clientRepository;

    @Test
    void save_and_findByCin_should_work() {
        Client c = Client.builder()
                .nom("Doe")
                .prenom("John")
                .cin("CIN123")
                .telephone("12345678")
                .adresse("Tunis")
                .build();

        clientRepository.save(c);

        assertThat(clientRepository.existsByCin("CIN123")).isTrue();
        assertThat(clientRepository.findByCin("CIN123")).isPresent();
    }

    @Test
    void should_fail_on_duplicate_cin() {
        Client c1 = Client.builder()
                .nom("A")
                .prenom("B")
                .cin("DUP1")
                .telephone("111")
                .adresse("Addr")
                .build();

        Client c2 = Client.builder()
                .nom("C")
                .prenom("D")
                .cin("DUP1")
                .telephone("222")
                .adresse("Addr2")
                .build();

        clientRepository.save(c1);

        assertThatThrownBy(() -> {
            clientRepository.save(c2);
            clientRepository.flush();
        }).isInstanceOf(Exception.class);
    }
}