package com.bank.inputBack.client.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientResponse {
    private Long id;
    private String nom;
    private String prenom;
    private String cin;
    private String telephone;
    private String adresse;
    private LocalDateTime dateCreation;
}