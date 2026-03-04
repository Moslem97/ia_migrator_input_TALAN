package com.bank.inputBack.credit.controller;

import com.bank.inputBack.credit.dto.CreditFolderIdResponse;
import com.bank.inputBack.credit.dto.CreditFolderRequest;
import com.bank.inputBack.credit.dto.CreditFolderResponse;
import com.bank.inputBack.credit.dto.CreditFolderStep1Request;
import com.bank.inputBack.credit.dto.CreditFolderStep2Request;
import com.bank.inputBack.credit.service.ICreditFolderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dossiers-credit")
@RequiredArgsConstructor
public class CreditFolderController {

    private final ICreditFolderService creditFolderService;
    @PostMapping
    public ResponseEntity<CreditFolderIdResponse> createDraft(
            @Valid @RequestBody CreditFolderRequest request) {
        CreditFolderIdResponse response = creditFolderService.createDraft(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping
    public ResponseEntity<List<CreditFolderResponse>> findAll() {
        return ResponseEntity.ok(creditFolderService.findAll());
    }
    @GetMapping("/{id}")
    public ResponseEntity<CreditFolderResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(creditFolderService.findById(id));
    }

    /**
     * PUT /api/dossiers-credit/{id}/etape1
     * Valide l'étape 1 (client + typeCredit) et passe step1Complete à true.
     */
    @PutMapping("/{id}/etape1")
    public ResponseEntity<CreditFolderResponse> completeStep1(
            @PathVariable Long id,
            @Valid @RequestBody CreditFolderStep1Request request) {
        return ResponseEntity.ok(creditFolderService.completeStep1(id, request));
    }

    /**
     * PUT /api/dossiers-credit/{id}/etape2
     * Valide l'étape 2 (infos financières) et passe step2Complete à true.
     */
    @PutMapping("/{id}/etape2")
    public ResponseEntity<CreditFolderResponse> completeStep2(
            @PathVariable Long id,
            @Valid @RequestBody CreditFolderStep2Request request) {
        return ResponseEntity.ok(creditFolderService.completeStep2(id, request));
    }
}
