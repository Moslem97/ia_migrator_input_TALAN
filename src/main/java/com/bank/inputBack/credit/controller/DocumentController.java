package com.bank.inputBack.credit.controller;

import com.bank.inputBack.credit.dto.DocumentResponse;
import com.bank.inputBack.credit.service.IDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/dossiers-credit/{id}/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final IDocumentService documentService;

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<List<DocumentResponse>> upload(
            @PathVariable Long id,
            @RequestParam("files") List<MultipartFile> files) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.uploadDocuments(id, files));
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> list(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.listDocuments(id));
    }


    @DeleteMapping("/{docId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @PathVariable Long docId) {
        documentService.deleteDocument(id, docId);
        return ResponseEntity.noContent().build();
    }
}
