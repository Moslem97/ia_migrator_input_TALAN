package com.bank.inputBack.auth.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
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
    private Date date_naissance;
}