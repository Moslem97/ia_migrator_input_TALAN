package com.bank.inputBack.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoginResponse {
    private String jwtToken;
    private long id;
    private String nom;
    private String prenom;
    private String email;
}
