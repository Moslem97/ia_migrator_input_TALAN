package com.bank.inputBack.credit.service;

import com.bank.inputBack.credit.dto.DocumentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IDocumentService {

    List<DocumentResponse> uploadDocuments(Long dossierId, List<MultipartFile> files);

    List<DocumentResponse> listDocuments(Long dossierId);

    void deleteDocument(Long dossierId, Long docId);
}
