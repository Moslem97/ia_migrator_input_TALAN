package com.bank.inputBack.credit.dto;

import com.bank.inputBack.credit.enums.CreditType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditFolderStep1Request {

    @NotNull(message = "clientId est obligatoire")
    private Long clientId;

    @NotNull(message = "typeCredit est obligatoire")
    private CreditType typeCredit;
}
