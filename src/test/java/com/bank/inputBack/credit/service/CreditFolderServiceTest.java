package com.bank.inputBack.credit.service;

import com.bank.inputBack.common.exception.ConflictException;
import com.bank.inputBack.common.exception.ResourceNotFoundException;
import com.bank.inputBack.credit.dto.BankActionRefuserRequest;
import com.bank.inputBack.credit.dto.CreditFolderIdResponse;
import com.bank.inputBack.credit.dto.CreditFolderRequest;
import com.bank.inputBack.credit.dto.CreditFolderResponse;
import com.bank.inputBack.credit.dto.CreditFolderStep1Request;
import com.bank.inputBack.credit.dto.CreditFolderStep2Request;
import com.bank.inputBack.credit.entity.CreditFolder;
import com.bank.inputBack.credit.entity.DocumentFolder;
import com.bank.inputBack.credit.enums.CreditType;
import com.bank.inputBack.credit.enums.FolderStatus;
import com.bank.inputBack.credit.repository.CreditFolderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreditFolderServiceTest {

    @Mock
    private CreditFolderRepository creditFolderRepository;

    @InjectMocks
    private CreditFolderService creditFolderService;

    private CreditFolderRequest validRequest;
    private CreditFolder savedFolder;

    @BeforeEach
    void setUp() {
        validRequest = CreditFolderRequest.builder()
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .agency("Agence Tunis")
                .requestedAmount(new BigDecimal("15000.000"))
                .durationInMonths(48)
                .annualRate(new BigDecimal("0.0750"))
                .personalContribution(new BigDecimal("2000.000"))
                .netMonthlyIncome(new BigDecimal("3500.000"))
                .monthlyCharges(new BigDecimal("500.000"))
                .build();

        savedFolder = CreditFolder.builder()
                .id(1L)
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .folderStatus(FolderStatus.DRAFT)
                .agency("Agence Tunis")
                .requestedAmount(new BigDecimal("15000.000"))
                .durationInMonths(48)
                .annualRate(new BigDecimal("0.0750"))
                .personalContribution(new BigDecimal("2000.000"))
                .netMonthlyIncome(new BigDecimal("3500.000"))
                .monthlyCharges(new BigDecimal("500.000"))
                .step1Complete(false)
                .step2Complete(false)
                .step3Complete(false)
                .creationDate(LocalDateTime.of(2026, 3, 3, 10, 0))
                .lastUpdateDate(LocalDateTime.of(2026, 3, 3, 10, 0))
                .build();
    }

    // ──────────────────────────────────────────
    //  createDraft
    // ──────────────────────────────────────────

    @Test
    @DisplayName("createDraft - doit sauvegarder le dossier et retourner son id")
    void createDraft_shouldSaveAndReturnId() {
        // Arrange
        when(creditFolderRepository.save(any(CreditFolder.class))).thenReturn(savedFolder);

        // Act
        CreditFolderIdResponse response = creditFolderService.createDraft(validRequest);

        // Assert
        assertThat(response.getId()).isEqualTo(1L);
        verify(creditFolderRepository).save(any(CreditFolder.class));
    }

    @Test
    @DisplayName("createDraft - doit forcer le statut DRAFT à la création")
    void createDraft_shouldForceDraftStatus() {
        // Arrange
        when(creditFolderRepository.save(any(CreditFolder.class))).thenReturn(savedFolder);

        // Act
        creditFolderService.createDraft(validRequest);

        // Assert
        ArgumentCaptor<CreditFolder> captor = ArgumentCaptor.forClass(CreditFolder.class);
        verify(creditFolderRepository).save(captor.capture());
        assertThat(captor.getValue().getFolderStatus()).isEqualTo(FolderStatus.DRAFT);
    }

    @Test
    @DisplayName("createDraft - doit mapper correctement tous les champs de la requête")
    void createDraft_shouldMapAllFields() {
        // Arrange
        when(creditFolderRepository.save(any(CreditFolder.class))).thenReturn(savedFolder);

        // Act
        creditFolderService.createDraft(validRequest);

        // Assert
        ArgumentCaptor<CreditFolder> captor = ArgumentCaptor.forClass(CreditFolder.class);
        verify(creditFolderRepository).save(captor.capture());

        CreditFolder folder = captor.getValue();
        assertThat(folder.getClientId()).isEqualTo(1L);
        assertThat(folder.getTypeCredit()).isEqualTo(CreditType.PERSONAL);
        assertThat(folder.getAgency()).isEqualTo("Agence Tunis");
        assertThat(folder.getRequestedAmount()).isEqualByComparingTo(new BigDecimal("15000.000"));
        assertThat(folder.getDurationInMonths()).isEqualTo(48);
    }

    // ──────────────────────────────────────────
    //  findAll
    // ──────────────────────────────────────────

    @Test
    @DisplayName("findAll - doit retourner la liste de tous les dossiers")
    void findAll_shouldReturnAllFolders() {
        // Arrange
        when(creditFolderRepository.findAll()).thenReturn(List.of(savedFolder));

        // Act
        List<CreditFolderResponse> result = creditFolderService.findAll();

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).getFolderStatus()).isEqualTo(FolderStatus.DRAFT);
        assertThat(result.get(0).getTypeCredit()).isEqualTo(CreditType.PERSONAL);
        verify(creditFolderRepository).findAll();
    }

    @Test
    @DisplayName("findAll - doit retourner une liste vide si aucun dossier en base")
    void findAll_shouldReturnEmptyList_whenNoneExist() {
        // Arrange
        when(creditFolderRepository.findAll()).thenReturn(List.of());

        // Act
        List<CreditFolderResponse> result = creditFolderService.findAll();

        // Assert
        assertThat(result).isEmpty();
    }

    // ──────────────────────────────────────────
    //  findById
    // ──────────────────────────────────────────

    @Test
    @DisplayName("findById - doit retourner le dossier quand l'id existe")
    void findById_shouldReturnFolder_whenExists() {
        // Arrange
        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(savedFolder));

        // Act
        CreditFolderResponse response = creditFolderService.findById(1L);

        // Assert
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getClientId()).isEqualTo(1L);
        assertThat(response.getFolderStatus()).isEqualTo(FolderStatus.DRAFT);
        assertThat(response.getTypeCredit()).isEqualTo(CreditType.PERSONAL);
        assertThat(response.getAgency()).isEqualTo("Agence Tunis");
        assertThat(response.getDurationInMonths()).isEqualTo(48);
    }

    @Test
    @DisplayName("findById - doit lancer ResourceNotFoundException quand l'id est inconnu")
    void findById_shouldThrowResourceNotFoundException_whenNotFound() {
        // Arrange
        when(creditFolderRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> creditFolderService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(creditFolderRepository).findById(99L);
    }

    @Test
    @DisplayName("findById - doit mapper tous les champs de l'entité vers le DTO de réponse")
    void findById_shouldMapAllResponseFields() {
        // Arrange
        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(savedFolder));

        // Act
        CreditFolderResponse response = creditFolderService.findById(1L);

        // Assert
        assertThat(response.getRequestedAmount()).isEqualByComparingTo(new BigDecimal("15000.000"));
        assertThat(response.getAnnualRate()).isEqualByComparingTo(new BigDecimal("0.0750"));
        assertThat(response.getPersonalContribution()).isEqualByComparingTo(new BigDecimal("2000.000"));
        assertThat(response.getNetMonthlyIncome()).isEqualByComparingTo(new BigDecimal("3500.000"));
        assertThat(response.getMonthlyCharges()).isEqualByComparingTo(new BigDecimal("500.000"));
        assertThat(response.getStep1Complete()).isFalse();
        assertThat(response.getStep2Complete()).isFalse();
        assertThat(response.getStep3Complete()).isFalse();
        assertThat(response.getCreationDate()).isEqualTo(LocalDateTime.of(2026, 3, 3, 10, 0));
    }

    // ──────────────────────────────────────────
    //  completeStep1
    // ──────────────────────────────────────────

    @Test
    @DisplayName("completeStep1 - doit mettre step1Complete à true et retourner le dossier mis à jour")
    void completeStep1_shouldSetStep1CompleteTrue_andReturnUpdatedFolder() {
        // Arrange
        CreditFolderStep1Request step1Request = CreditFolderStep1Request.builder()
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .build();

        CreditFolder updatedFolder = CreditFolder.builder()
                .id(1L)
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .folderStatus(FolderStatus.DRAFT)
                .step1Complete(true)
                .step2Complete(false)
                .step3Complete(false)
                .creationDate(LocalDateTime.of(2026, 3, 3, 10, 0))
                .lastUpdateDate(LocalDateTime.of(2026, 3, 3, 11, 0))
                .build();

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(savedFolder));
        when(creditFolderRepository.save(any(CreditFolder.class))).thenReturn(updatedFolder);

        // Act
        CreditFolderResponse response = creditFolderService.completeStep1(1L, step1Request);

        // Assert
        assertThat(response.getStep1Complete()).isTrue();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTypeCredit()).isEqualTo(CreditType.PERSONAL);
        verify(creditFolderRepository).findById(1L);
        verify(creditFolderRepository).save(any(CreditFolder.class));
    }

    @Test
    @DisplayName("completeStep1 - doit mettre à jour clientId et typeCredit dans l'entité")
    void completeStep1_shouldUpdateClientIdAndTypeCredit() {
        // Arrange
        CreditFolderStep1Request step1Request = CreditFolderStep1Request.builder()
                .clientId(42L)
                .typeCredit(CreditType.MORTGAGE)
                .build();

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(savedFolder));
        when(creditFolderRepository.save(any(CreditFolder.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        creditFolderService.completeStep1(1L, step1Request);

        // Assert
        ArgumentCaptor<CreditFolder> captor = ArgumentCaptor.forClass(CreditFolder.class);
        verify(creditFolderRepository).save(captor.capture());

        CreditFolder captured = captor.getValue();
        assertThat(captured.getClientId()).isEqualTo(42L);
        assertThat(captured.getTypeCredit()).isEqualTo(CreditType.MORTGAGE);
        assertThat(captured.getStep1Complete()).isTrue();
    }

    @Test
    @DisplayName("completeStep1 - doit lancer ResourceNotFoundException si dossier introuvable")
    void completeStep1_shouldThrowResourceNotFoundException_whenFolderNotFound() {
        // Arrange
        CreditFolderStep1Request step1Request = CreditFolderStep1Request.builder()
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .build();

        when(creditFolderRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> creditFolderService.completeStep1(99L, step1Request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(creditFolderRepository, never()).save(any());
    }

    // ──────────────────────────────────────────
    //  completeStep2
    // ──────────────────────────────────────────

    private CreditFolderStep2Request validStep2Request() {
        return CreditFolderStep2Request.builder()
                .requestedAmount(new BigDecimal("15000.000"))
                .durationInMonths(48)
                .annualRate(new BigDecimal("0.0750"))
                .personalContribution(new BigDecimal("2000.000"))
                .netMonthlyIncome(new BigDecimal("3500.000"))
                .monthlyCharges(new BigDecimal("500.000"))
                .build();
    }

    @Test
    @DisplayName("completeStep2 - doit mettre step2Complete à true et retourner le dossier mis à jour")
    void completeStep2_shouldSetStep2CompleteTrue_andReturnUpdatedFolder() {
        // Arrange
        CreditFolder updatedFolder = CreditFolder.builder()
                .id(1L)
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .folderStatus(FolderStatus.DRAFT)
                .requestedAmount(new BigDecimal("15000.000"))
                .durationInMonths(48)
                .annualRate(new BigDecimal("0.0750"))
                .personalContribution(new BigDecimal("2000.000"))
                .netMonthlyIncome(new BigDecimal("3500.000"))
                .monthlyCharges(new BigDecimal("500.000"))
                .step1Complete(true)
                .step2Complete(true)
                .step3Complete(false)
                .creationDate(LocalDateTime.of(2026, 3, 3, 10, 0))
                .lastUpdateDate(LocalDateTime.of(2026, 3, 4, 9, 0))
                .build();

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(savedFolder));
        when(creditFolderRepository.save(any(CreditFolder.class))).thenReturn(updatedFolder);

        // Act
        CreditFolderResponse response = creditFolderService.completeStep2(1L, validStep2Request());

        // Assert
        assertThat(response.getStep2Complete()).isTrue();
        assertThat(response.getRequestedAmount()).isEqualByComparingTo(new BigDecimal("15000.000"));
        assertThat(response.getDurationInMonths()).isEqualTo(48);
        verify(creditFolderRepository).findById(1L);
        verify(creditFolderRepository).save(any(CreditFolder.class));
    }

    @Test
    @DisplayName("completeStep2 - doit mapper tous les champs financiers dans l'entité")
    void completeStep2_shouldMapAllFinancialFields() {
        // Arrange
        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(savedFolder));
        when(creditFolderRepository.save(any(CreditFolder.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        creditFolderService.completeStep2(1L, validStep2Request());

        // Assert
        ArgumentCaptor<CreditFolder> captor = ArgumentCaptor.forClass(CreditFolder.class);
        verify(creditFolderRepository).save(captor.capture());

        CreditFolder captured = captor.getValue();
        assertThat(captured.getRequestedAmount()).isEqualByComparingTo(new BigDecimal("15000.000"));
        assertThat(captured.getDurationInMonths()).isEqualTo(48);
        assertThat(captured.getAnnualRate()).isEqualByComparingTo(new BigDecimal("0.0750"));
        assertThat(captured.getPersonalContribution()).isEqualByComparingTo(new BigDecimal("2000.000"));
        assertThat(captured.getNetMonthlyIncome()).isEqualByComparingTo(new BigDecimal("3500.000"));
        assertThat(captured.getMonthlyCharges()).isEqualByComparingTo(new BigDecimal("500.000"));
        assertThat(captured.getStep2Complete()).isTrue();
    }

    @Test
    @DisplayName("completeStep2 - doit lancer ResourceNotFoundException si dossier introuvable")
    void completeStep2_shouldThrowResourceNotFoundException_whenFolderNotFound() {
        // Arrange
        when(creditFolderRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> creditFolderService.completeStep2(99L, validStep2Request()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(creditFolderRepository, never()).save(any());
    }

    // ──────────────────────────────────────────
    //  submitFolder
    // ──────────────────────────────────────────

    private CreditFolder buildReadyFolder() {
        DocumentFolder doc = DocumentFolder.builder()
                .id(1L)
                .fileName("justificatif.pdf")
                .storagePath("/storage/justificatif.pdf")
                .build();

        List<DocumentFolder> docs = new ArrayList<>();
        docs.add(doc);

        return CreditFolder.builder()
                .id(1L)
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .folderStatus(FolderStatus.DRAFT)
                .agency("Agence Tunis")
                .requestedAmount(new BigDecimal("15000.000"))
                .durationInMonths(48)
                .annualRate(new BigDecimal("0.0750"))
                .personalContribution(new BigDecimal("2000.000"))
                .netMonthlyIncome(new BigDecimal("3500.000"))
                .monthlyCharges(new BigDecimal("500.000"))
                .step1Complete(true)
                .step2Complete(true)
                .step3Complete(true)
                .creationDate(LocalDateTime.of(2026, 3, 3, 10, 0))
                .lastUpdateDate(LocalDateTime.of(2026, 3, 3, 11, 0))
                .documents(docs)
                .build();
    }

    @Test
    @DisplayName("submitFolder - doit passer le statut à SUBMITTED et retourner le dossier mis à jour")
    void submitFolder_shouldSetStatusToSubmitted_andReturnUpdatedFolder() {
        // Arrange
        CreditFolder readyFolder = buildReadyFolder();
        CreditFolder submittedFolder = CreditFolder.builder()
                .id(1L)
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .folderStatus(FolderStatus.SUBMITTED)
                .agency("Agence Tunis")
                .requestedAmount(new BigDecimal("15000.000"))
                .durationInMonths(48)
                .annualRate(new BigDecimal("0.0750"))
                .personalContribution(new BigDecimal("2000.000"))
                .netMonthlyIncome(new BigDecimal("3500.000"))
                .monthlyCharges(new BigDecimal("500.000"))
                .step1Complete(true)
                .step2Complete(true)
                .step3Complete(true)
                .creationDate(LocalDateTime.of(2026, 3, 3, 10, 0))
                .lastUpdateDate(LocalDateTime.of(2026, 3, 3, 12, 0))
                .build();

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(readyFolder));
        when(creditFolderRepository.save(any(CreditFolder.class))).thenReturn(submittedFolder);

        // Act
        CreditFolderResponse response = creditFolderService.submitFolder(1L);

        // Assert
        assertThat(response.getFolderStatus()).isEqualTo(FolderStatus.SUBMITTED);
        assertThat(response.getId()).isEqualTo(1L);
        verify(creditFolderRepository).findById(1L);
        verify(creditFolderRepository).save(any(CreditFolder.class));
    }

    @Test
    @DisplayName("submitFolder - doit lancer ResourceNotFoundException si dossier introuvable")
    void submitFolder_shouldThrowResourceNotFoundException_whenFolderNotFound() {
        // Arrange
        when(creditFolderRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> creditFolderService.submitFolder(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(creditFolderRepository, never()).save(any());
    }

    @Test
    @DisplayName("submitFolder - doit lancer ConflictException si le dossier n'est pas en statut DRAFT")
    void submitFolder_shouldThrowConflictException_whenNotDraft() {
        // Arrange
        CreditFolder alreadySubmitted = CreditFolder.builder()
                .id(1L)
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .folderStatus(FolderStatus.SUBMITTED)
                .step1Complete(true)
                .step2Complete(true)
                .step3Complete(true)
                .documents(buildReadyFolder().getDocuments())
                .build();

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(alreadySubmitted));

        // Act & Assert
        assertThatThrownBy(() -> creditFolderService.submitFolder(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("DRAFT");

        verify(creditFolderRepository, never()).save(any());
    }

    @Test
    @DisplayName("submitFolder - doit lancer ConflictException si une étape est incomplète")
    void submitFolder_shouldThrowConflictException_whenStepIncomplete() {
        // Arrange
        CreditFolder incompleteFolder = CreditFolder.builder()
                .id(1L)
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .folderStatus(FolderStatus.DRAFT)
                .step1Complete(true)
                .step2Complete(true)
                .step3Complete(false)
                .documents(buildReadyFolder().getDocuments())
                .build();

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(incompleteFolder));

        // Act & Assert
        assertThatThrownBy(() -> creditFolderService.submitFolder(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("étapes");

        verify(creditFolderRepository, never()).save(any());
    }

    @Test
    @DisplayName("submitFolder - doit lancer ConflictException si step1 est incomplète")
    void submitFolder_shouldThrowConflictException_whenStep1Incomplete() {
        // Arrange
        CreditFolder incompleteFolder = CreditFolder.builder()
                .id(1L)
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .folderStatus(FolderStatus.DRAFT)
                .step1Complete(false)
                .step2Complete(true)
                .step3Complete(true)
                .documents(buildReadyFolder().getDocuments())
                .build();

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(incompleteFolder));

        // Act & Assert
        assertThatThrownBy(() -> creditFolderService.submitFolder(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("étapes");

        verify(creditFolderRepository, never()).save(any());
    }

    @Test
    @DisplayName("submitFolder - doit lancer ConflictException si aucun document n'est joint")
    void submitFolder_shouldThrowConflictException_whenNoDocuments() {
        // Arrange
        CreditFolder noDocsFolder = CreditFolder.builder()
                .id(1L)
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .folderStatus(FolderStatus.DRAFT)
                .step1Complete(true)
                .step2Complete(true)
                .step3Complete(true)
                .documents(new ArrayList<>())
                .build();

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(noDocsFolder));

        // Act & Assert
        assertThatThrownBy(() -> creditFolderService.submitFolder(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("document");

        verify(creditFolderRepository, never()).save(any());
    }

    @Test
    @DisplayName("submitFolder - doit mettre à jour le statut à SUBMITTED dans l'entité persistée")
    void submitFolder_shouldPersistSubmittedStatus() {
        // Arrange
        CreditFolder readyFolder = buildReadyFolder();

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(readyFolder));
        when(creditFolderRepository.save(any(CreditFolder.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        creditFolderService.submitFolder(1L);

        // Assert
        ArgumentCaptor<CreditFolder> captor = ArgumentCaptor.forClass(CreditFolder.class);
        verify(creditFolderRepository).save(captor.capture());
        assertThat(captor.getValue().getFolderStatus()).isEqualTo(FolderStatus.SUBMITTED);
    }

    // ──────────────────────────────────────────
    //  Bank actions: demarrerTraitement, valider, refuser, annuler
    // ──────────────────────────────────────────

    @Test
    @DisplayName("demarrerTraitement - passe à IN_PROGRESS si SUBMITTED")
    void demarrerTraitement_shouldSetInProgress() {
        CreditFolder folder = buildReadyFolder();
        folder.setFolderStatus(FolderStatus.SUBMITTED);
        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(folder));
        when(creditFolderRepository.save(any(CreditFolder.class))).thenAnswer(inv -> inv.getArgument(0));
        CreditFolderResponse resp = creditFolderService.demarrerTraitement(1L);
        assertThat(resp.getFolderStatus()).isEqualTo(FolderStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("demarrerTraitement - refuse si pas SUBMITTED")
    void demarrerTraitement_shouldThrowIfNotSubmitted() {
        CreditFolder folder = buildReadyFolder();
        folder.setFolderStatus(FolderStatus.DRAFT);
        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(folder));
        assertThatThrownBy(() -> creditFolderService.demarrerTraitement(1L)).isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("valider - passe à APPROVED si IN_PROGRESS")
    void valider_shouldSetApproved() {
        CreditFolder folder = buildReadyFolder();
        folder.setFolderStatus(FolderStatus.IN_PROGRESS);
        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(folder));
        when(creditFolderRepository.save(any(CreditFolder.class))).thenAnswer(inv -> inv.getArgument(0));
        CreditFolderResponse resp = creditFolderService.valider(1L);
        assertThat(resp.getFolderStatus()).isEqualTo(FolderStatus.APPROVED);
    }

    @Test
    @DisplayName("valider - refuse si pas IN_PROGRESS")
    void valider_shouldThrowIfNotInProgress() {
        CreditFolder folder = buildReadyFolder();
        folder.setFolderStatus(FolderStatus.SUBMITTED);
        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(folder));
        assertThatThrownBy(() -> creditFolderService.valider(1L)).isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("refuser - passe à REJECTED et enregistre motif si IN_PROGRESS")
    void refuser_shouldSetRejectedAndMotif() {
        CreditFolder folder = buildReadyFolder();
        folder.setFolderStatus(FolderStatus.IN_PROGRESS);
        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(folder));
        when(creditFolderRepository.save(any(CreditFolder.class))).thenAnswer(inv -> inv.getArgument(0));
        BankActionRefuserRequest req = BankActionRefuserRequest.builder().motif("Non solvable").build();
        CreditFolderResponse resp = creditFolderService.refuser(1L, req);
        assertThat(resp.getFolderStatus()).isEqualTo(FolderStatus.REJECTED);
        assertThat(resp.getMotifRefus()).isEqualTo("Non solvable");
    }

    @Test
    @DisplayName("refuser - refuse si pas IN_PROGRESS")
    void refuser_shouldThrowIfNotInProgress() {
        CreditFolder folder = buildReadyFolder();
        folder.setFolderStatus(FolderStatus.SUBMITTED);
        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(folder));
        BankActionRefuserRequest req = BankActionRefuserRequest.builder().motif("Non solvable").build();
        assertThatThrownBy(() -> creditFolderService.refuser(1L, req)).isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("annuler - passe à CANCELLED si DRAFT/SUBMITTED/IN_PROGRESS")
    void annuler_shouldSetCancelled() {
        for (FolderStatus status : List.of(FolderStatus.DRAFT, FolderStatus.SUBMITTED, FolderStatus.IN_PROGRESS)) {
            CreditFolder folder = buildReadyFolder();
            folder.setFolderStatus(status);
            when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(folder));
            when(creditFolderRepository.save(any(CreditFolder.class))).thenAnswer(inv -> inv.getArgument(0));
            CreditFolderResponse resp = creditFolderService.annuler(1L);
            assertThat(resp.getFolderStatus()).isEqualTo(FolderStatus.CANCELLED);
        }
    }

    @Test
    @DisplayName("annuler - refuse si déjà APPROVED/REJECTED/CANCELLED")
    void annuler_shouldThrowIfFinalStatus() {
        for (FolderStatus status : List.of(FolderStatus.APPROVED, FolderStatus.REJECTED, FolderStatus.CANCELLED)) {
            CreditFolder folder = buildReadyFolder();
            folder.setFolderStatus(status);
            when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(folder));
            assertThatThrownBy(() -> creditFolderService.annuler(1L)).isInstanceOf(ConflictException.class);
        }
    }
}
