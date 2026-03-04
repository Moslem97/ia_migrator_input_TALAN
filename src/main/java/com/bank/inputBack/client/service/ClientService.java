package com.bank.inputBack.client.service;

import com.bank.inputBack.client.dto.ClientRequest;
import com.bank.inputBack.client.dto.ClientResponse;
import java.util.List;

public interface ClientService {
    List<ClientResponse> getAllClients();
    ClientResponse createClient(ClientRequest request);
    ClientResponse updateClient(Long id, ClientRequest request);
    void deleteClient(Long id);
    ClientResponse getClientByCin(String cin);
}