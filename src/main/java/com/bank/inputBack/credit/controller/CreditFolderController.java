package com.bank.inputBack.credit.controller;

import com.bank.inputBack.credit.dto.BankActionRefuserRequest;
import com.bank.inputBack.credit.dto.CreditFolderIdResponse;
import com.bank.inputBack.credit.dto.CreditFolderRequest;
import com.bank.inputBack.credit.dto.CreditFolderResponse;
import com.bank.inputBack.credit.dto.CreditFolderStep1Request;
import com.bank.inputBack.credit.dto.CreditFolderStep2Request;
import com.bank.inputBack.credit.service.ICreditFolderService;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PutMapping("/{id}/etape1")
    public ResponseEntity<CreditFolderResponse> completeStep1(
            @PathVariable Long id,
            @Valid @RequestBody CreditFolderStep1Request request) {
        return ResponseEntity.ok(creditFolderService.completeStep1(id, request));
    }
    
    @PutMapping("/{id}/etape2")
    public ResponseEntity<CreditFolderResponse> completeStep2(
            @PathVariable Long id,
            @Valid @RequestBody CreditFolderStep2Request request) {
        return ResponseEntity.ok(creditFolderService.completeStep2(id, request));
    }

    @PostMapping("/{id}/soumettre")
    public ResponseEntity<CreditFolderResponse> submitFolder(@PathVariable Long id) {
        return ResponseEntity.ok(creditFolderService.submitFolder(id));
    }

    /**
     * POST /api/dossiers-credit/{id}/demarrer-traitement  — Admin uniquement
     * Transition : SUBMITTED → IN_PROGRESS
     */
    @PostMapping("/{id}/demarrer-traitement")
    
    public ResponseEntity<CreditFolderResponse> demarrerTraitement(@PathVariable Long id) {
        return ResponseEntity.ok(creditFolderService.demarrerTraitement(id));
    }

    /**
     * POST /api/dossiers-credit/{id}/valider  — Admin uniquement
     * Transition : IN_PROGRESS → APPROVED
     */
    @PostMapping("/{id}/valider")
    
    public ResponseEntity<CreditFolderResponse> valider(@PathVariable Long id) {
        return ResponseEntity.ok(creditFolderService.valider(id));
    }

    /**
     * POST /api/dossiers-credit/{id}/refuser  — Admin uniquement
     * Transition : IN_PROGRESS → REJECTED  (motif obligatoire)
     */
    @PostMapping("/{id}/refuser")
    
    public ResponseEntity<CreditFolderResponse> refuser(
            @PathVariable Long id,
            @Valid @RequestBody BankActionRefuserRequest request) {
        return ResponseEntity.ok(creditFolderService.refuser(id, request));
    }

    /**
     * POST /api/dossiers-credit/{id}/annuler  — Admin uniquement
     * Transition : DRAFT | SUBMITTED | IN_PROGRESS → CANCELLED
     */
    @PostMapping("/{id}/annuler")
    
    public ResponseEntity<CreditFolderResponse> annuler(@PathVariable Long id) {
        return ResponseEntity.ok(creditFolderService.annuler(id));
    }
}
