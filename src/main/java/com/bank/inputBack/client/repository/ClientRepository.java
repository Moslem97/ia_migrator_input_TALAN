package com.bank.inputBack.client.repository;

import com.bank.inputBack.client.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    boolean existsByCin(String cin);
    Optional<Client> findByCin(String cin);
    boolean existsByCinAndIdNot(String cin, Long id);
}