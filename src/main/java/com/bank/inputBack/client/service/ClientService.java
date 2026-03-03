package com.bank.inputBack.client.service;

import com.bank.inputBack.client.dto.ClientResponse;
import java.util.List;

public interface ClientService {
    List<ClientResponse> getAllClients();
}