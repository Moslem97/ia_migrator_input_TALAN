package com.bank.inputBack.dashboard.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyStatDto {
    private String label;      
    private long submitted;
    private long validated;
}
