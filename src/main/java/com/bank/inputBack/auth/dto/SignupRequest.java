package com.bank.inputBack.auth.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {
    private String nom;
    private String prenom;
    private String email;
    private String password;
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonProperty("date_naissance")
    private Date dateNaissance;
}