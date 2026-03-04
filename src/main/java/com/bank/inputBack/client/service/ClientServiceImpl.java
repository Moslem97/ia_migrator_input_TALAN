package com.bank.inputBack.client.service;

import com.bank.inputBack.client.dto.ClientRequest;
import com.bank.inputBack.client.dto.ClientResponse;
import com.bank.inputBack.client.entity.Client;
import com.bank.inputBack.client.repository.ClientRepository;
import com.bank.inputBack.common.exception.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    @Override
    public List<ClientResponse> getAllClients() {
        return clientRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ClientResponse createClient(ClientRequest request) {
        if (clientRepository.existsByCin(request.getCin())) {
            throw new ConflictException("Client with CIN " + request.getCin() + " already exists");
        }

        Client client = Client.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .cin(request.getCin())
                .telephone(request.getTelephone())
                .adresse(request.getAdresse())
                .build();

        Client savedClient = clientRepository.save(client);
        return toResponse(savedClient);
    }

    private ClientResponse toResponse(Client c) {
        return ClientResponse.builder()
                .id(c.getId())
                .nom(c.getNom())
                .prenom(c.getPrenom())
                .cin(c.getCin())
                .telephone(c.getTelephone())
                .adresse(c.getAdresse())
                .dateCreation(c.getDateCreation())
                .build();
    }
}