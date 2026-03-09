package com.bank.inputBack.dashboard.dto;

import com.bank.inputBack.credit.enums.CreditType;
import com.bank.inputBack.credit.enums.FolderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecentFolderDto {
    private Long id;
    private String clientFullName;
    private CreditType creditType;
    private BigDecimal requestedAmount;
    private FolderStatus folderStatus;
    private LocalDateTime creationDate;
}
