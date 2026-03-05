package com.bank.inputBack.credit.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankActionRefuserRequest {

    @NotBlank(message = "Le motif de refus est obligatoire")
    private String motif;
}
