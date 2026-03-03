package com.bank.inputBack.credit.dto;

import com.bank.inputBack.credit.enums.CreditType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditFolderRequest {

    @NotNull
    private Long clientId;

    @NotNull
    private CreditType typeCredit;

    private String agency;

    private BigDecimal requestedAmount;

    private Integer durationInMonths;

    private BigDecimal annualRate;

    private BigDecimal personalContribution;

    private BigDecimal netMonthlyIncome;

    private BigDecimal monthlyCharges;
}
