package com.bank.inputBack.credit.dto;

import com.bank.inputBack.credit.enums.CreditType;
import com.bank.inputBack.credit.enums.FolderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CreditFolderResponse {

    private Long id;

    private Long clientId;

    private CreditType typeCredit;

    private FolderStatus folderStatus;

    private String agency;

    private BigDecimal requestedAmount;

    private Integer durationInMonths;

    private BigDecimal annualRate;

    private BigDecimal personalContribution;

    private BigDecimal estimatedMonthlyPayment;

    private BigDecimal netMonthlyIncome;

    private BigDecimal monthlyCharges;

    private Boolean step1Complete;
    private Boolean step2Complete;
    private Boolean step3Complete;

    private String motifRefus;

    private LocalDateTime creationDate;
    private LocalDateTime lastUpdateDate;
}
