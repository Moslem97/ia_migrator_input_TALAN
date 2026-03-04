package com.bank.inputBack.credit.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CreditFolderStep2Request {

    @NotNull(message = "requestedAmount est obligatoire")
    @DecimalMin(value = "0.0", message = "requestedAmount doit être >= 0")
    private BigDecimal requestedAmount;

    @NotNull(message = "durationInMonths est obligatoire")
    @Min(value = 0, message = "durationInMonths doit être >= 0")
    private Integer durationInMonths;

    @NotNull(message = "annualRate est obligatoire")
    @DecimalMin(value = "0.0", message = "annualRate doit être >= 0")
    private BigDecimal annualRate;

    @DecimalMin(value = "0.0", message = "personalContribution doit être >= 0")
    private BigDecimal personalContribution;

    @NotNull(message = "netMonthlyIncome est obligatoire")
    @DecimalMin(value = "0.0", message = "netMonthlyIncome doit être >= 0")
    private BigDecimal netMonthlyIncome;

    @DecimalMin(value = "0.0", message = "monthlyCharges doit être >= 0")
    private BigDecimal monthlyCharges;
}
