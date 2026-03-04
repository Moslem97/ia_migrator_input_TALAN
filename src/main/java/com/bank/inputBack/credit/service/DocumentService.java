package com.bank.inputBack.credit.service;

import com.bank.inputBack.common.exception.ResourceNotFoundException;
import com.bank.inputBack.credit.dto.DocumentResponse;
import com.bank.inputBack.credit.entity.CreditFolder;
import com.bank.inputBack.credit.entity.DocumentFolder;
import com.bank.inputBack.credit.repository.CreditFolderRepository;
import com.bank.inputBack.credit.repository.DocumentFolderRepository;
import com.bank.inputBack.credit.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DocumentService implements IDocumentService {

    private final CreditFolderRepository creditFolderRepository;
    private final DocumentFolderRepository documentFolderRepository;
    private final StorageService storageService;

    @Override
    @Transactional
    public List<DocumentResponse> uploadDocuments(Long dossierId, List<MultipartFile> files) {
        CreditFolder folder = creditFolderRepository.findById(dossierId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Dossier crédit introuvable avec l'id : " + dossierId));

        List<DocumentResponse> responses = files.stream().map(file -> {
            String path = storageService.store(dossierId, file);
            DocumentFolder doc = DocumentFolder.builder()
                    .folder(folder)
                    .fileName(file.getOriginalFilename())
                    .storagePath(path)
                    .build();
            DocumentFolder saved = documentFolderRepository.save(doc);
            return toResponse(saved);
        }).collect(Collectors.toList());

        folder.setStep3Complete(true);
        creditFolderRepository.save(folder);

        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> listDocuments(Long dossierId) {
        if (!creditFolderRepository.existsById(dossierId)) {
            throw new ResourceNotFoundException(
                    "Dossier crédit introuvable avec l'id : " + dossierId);
        }
        return documentFolderRepository.findByFolderId(dossierId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteDocument(Long dossierId, Long docId) {
        if (!creditFolderRepository.existsById(dossierId)) {
            throw new ResourceNotFoundException(
                    "Dossier crédit introuvable avec l'id : " + dossierId);
        }
        DocumentFolder doc = documentFolderRepository.findById(docId)
                .filter(d -> d.getFolder().getId().equals(dossierId))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Document introuvable avec l'id : " + docId));

        storageService.delete(doc.getStoragePath());
        documentFolderRepository.delete(doc);
    }

    // ──────────────────────────────────────────
    private DocumentResponse toResponse(DocumentFolder doc) {
        return DocumentResponse.builder()
                .id(doc.getId())
                .fileName(doc.getFileName())
                .storagePath(doc.getStoragePath())
                .uploadDate(doc.getUploadDate())
                .build();
    }
}
