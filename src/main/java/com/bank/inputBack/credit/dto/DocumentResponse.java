package com.bank.inputBack.credit.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentResponse {

    private Long id;
    private String fileName;
    private String storagePath;
    private LocalDateTime uploadDate;
}
