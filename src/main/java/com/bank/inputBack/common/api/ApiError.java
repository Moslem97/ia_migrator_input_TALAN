package com.bank.inputBack.common.api;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiError {
    private String timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
}