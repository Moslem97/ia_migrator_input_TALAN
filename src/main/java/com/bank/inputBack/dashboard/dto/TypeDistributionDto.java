package com.bank.inputBack.dashboard.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TypeDistributionDto {
    private String type;   
    private long count;
}
