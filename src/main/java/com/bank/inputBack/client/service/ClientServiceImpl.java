package com.bank.inputBack.client.service;

import com.bank.inputBack.client.dto.ClientRequest;
import com.bank.inputBack.client.dto.ClientResponse;
import com.bank.inputBack.client.entity.Client;
import com.bank.inputBack.client.repository.ClientRepository;
import com.bank.inputBack.common.exception.ConflictException;
import com.bank.inputBack.common.exception.ResourceNotFoundException;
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

    @Override
    public ClientResponse updateClient(Long id, ClientRequest request) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        if (clientRepository.existsByCinAndIdNot(request.getCin(), id)) {
            throw new ConflictException("Client with CIN " + request.getCin() + " already exists");
        }

        client.setNom(request.getNom());
        client.setPrenom(request.getPrenom());
        client.setCin(request.getCin());
        client.setTelephone(request.getTelephone());
        client.setAdresse(request.getAdresse());

        return toResponse(clientRepository.save(client));
    }

    @Override
    public void deleteClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Client with id " + id + " not found");
        }
        clientRepository.deleteById(id);
    }

    @Override
    public ClientResponse getClientByCin(String cin) {
        Client client = clientRepository.findByCin(cin)
                .orElseThrow(() -> new ResourceNotFoundException("Client with CIN " + cin + " not found"));
        return toResponse(client);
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