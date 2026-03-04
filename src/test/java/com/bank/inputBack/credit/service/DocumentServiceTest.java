package com.bank.inputBack.credit.service;

import com.bank.inputBack.common.exception.ResourceNotFoundException;
import com.bank.inputBack.credit.dto.DocumentResponse;
import com.bank.inputBack.credit.entity.CreditFolder;
import com.bank.inputBack.credit.entity.DocumentFolder;
import com.bank.inputBack.credit.enums.CreditType;
import com.bank.inputBack.credit.enums.FolderStatus;
import com.bank.inputBack.credit.repository.CreditFolderRepository;
import com.bank.inputBack.credit.repository.DocumentFolderRepository;
import com.bank.inputBack.credit.storage.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private CreditFolderRepository creditFolderRepository;

    @Mock
    private DocumentFolderRepository documentFolderRepository;

    @Mock
    private StorageService storageService;

    @InjectMocks
    private DocumentService documentService;

    private CreditFolder folder;
    private DocumentFolder savedDoc;

    @BeforeEach
    void setUp() {
        folder = CreditFolder.builder()
                .id(1L)
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .folderStatus(FolderStatus.DRAFT)
                .step1Complete(true)
                .step2Complete(false)
                .step3Complete(false)
                .creationDate(LocalDateTime.of(2026, 3, 4, 9, 0))
                .lastUpdateDate(LocalDateTime.of(2026, 3, 4, 9, 0))
                .build();

        savedDoc = DocumentFolder.builder()
                .id(1L)
                .folder(folder)
                .fileName("contrat.pdf")
                .storagePath("1/uuid_contrat.pdf")
                .uploadDate(LocalDateTime.of(2026, 3, 4, 9, 0))
                .build();
    }

    // ──────────────────────────────────────────
    //  uploadDocuments
    // ──────────────────────────────────────────

    @Test
    @DisplayName("uploadDocuments - doit stocker les fichiers et persister les métadonnées")
    void uploadDocuments_shouldStoreFilesAndPersistMetadata() {
        // Arrange
        MockMultipartFile file = new MockMultipartFile(
                "files", "contrat.pdf", MediaType.APPLICATION_PDF_VALUE, "content".getBytes());

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(folder));
        when(storageService.store(eq(1L), any())).thenReturn("1/uuid_contrat.pdf");
        when(documentFolderRepository.save(any(DocumentFolder.class))).thenReturn(savedDoc);

        // Act
        List<DocumentResponse> result = documentService.uploadDocuments(1L, List.of(file));

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFileName()).isEqualTo("contrat.pdf");
        assertThat(result.get(0).getStoragePath()).isEqualTo("1/uuid_contrat.pdf");
        verify(storageService).store(eq(1L), any());
        verify(documentFolderRepository).save(any(DocumentFolder.class));
    }

    @Test
    @DisplayName("uploadDocuments - doit stocker plusieurs fichiers en une seule requête")
    void uploadDocuments_shouldHandleMultipleFiles() {
        // Arrange
        MockMultipartFile file1 = new MockMultipartFile(
                "files", "f1.pdf", MediaType.APPLICATION_PDF_VALUE, "c1".getBytes());
        MockMultipartFile file2 = new MockMultipartFile(
                "files", "f2.jpg", MediaType.IMAGE_JPEG_VALUE, "c2".getBytes());

        DocumentFolder doc2 = DocumentFolder.builder()
                .id(2L).folder(folder).fileName("f2.jpg").storagePath("1/uuid_f2.jpg")
                .uploadDate(LocalDateTime.of(2026, 3, 4, 9, 1))
                .build();

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(folder));
        when(storageService.store(eq(1L), any()))
                .thenReturn("1/uuid_f1.pdf")
                .thenReturn("1/uuid_f2.jpg");
        when(documentFolderRepository.save(any(DocumentFolder.class)))
                .thenReturn(savedDoc)
                .thenReturn(doc2);

        // Act
        List<DocumentResponse> result = documentService.uploadDocuments(1L, List.of(file1, file2));

        // Assert
        assertThat(result).hasSize(2);
        verify(storageService, times(2)).store(eq(1L), any());
        verify(documentFolderRepository, times(2)).save(any(DocumentFolder.class));
    }

    @Test
    @DisplayName("uploadDocuments - doit mapper correctement fileName et storagePath")
    void uploadDocuments_shouldSetCorrectFileNameAndStoragePath() {
        // Arrange
        MockMultipartFile file = new MockMultipartFile(
                "files", "contrat.pdf", MediaType.APPLICATION_PDF_VALUE, "content".getBytes());

        when(creditFolderRepository.findById(1L)).thenReturn(Optional.of(folder));
        when(storageService.store(eq(1L), any())).thenReturn("1/uuid_contrat.pdf");
        when(documentFolderRepository.save(any(DocumentFolder.class))).thenAnswer(inv -> {
            DocumentFolder d = inv.getArgument(0);
            d.setUploadDate(LocalDateTime.of(2026, 3, 4, 9, 0));
            return d;
        });

        // Act
        documentService.uploadDocuments(1L, List.of(file));

        // Assert
        ArgumentCaptor<DocumentFolder> captor = ArgumentCaptor.forClass(DocumentFolder.class);
        verify(documentFolderRepository).save(captor.capture());
        assertThat(captor.getValue().getFileName()).isEqualTo("contrat.pdf");
        assertThat(captor.getValue().getStoragePath()).isEqualTo("1/uuid_contrat.pdf");
        assertThat(captor.getValue().getFolder()).isEqualTo(folder);
    }

    @Test
    @DisplayName("uploadDocuments - doit lancer ResourceNotFoundException si dossier introuvable")
    void uploadDocuments_shouldThrowResourceNotFoundException_whenFolderNotFound() {
        // Arrange
        MockMultipartFile file = new MockMultipartFile(
                "files", "doc.pdf", MediaType.APPLICATION_PDF_VALUE, "content".getBytes());
        when(creditFolderRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> documentService.uploadDocuments(99L, List.of(file)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(storageService, never()).store(any(), any());
        verify(documentFolderRepository, never()).save(any());
    }

    // ──────────────────────────────────────────
    //  listDocuments
    // ──────────────────────────────────────────

    @Test
    @DisplayName("listDocuments - doit retourner la liste des documents du dossier")
    void listDocuments_shouldReturnAllDocumentsForFolder() {
        // Arrange
        when(creditFolderRepository.existsById(1L)).thenReturn(true);
        when(documentFolderRepository.findByFolderId(1L)).thenReturn(List.of(savedDoc));

        // Act
        List<DocumentResponse> result = documentService.listDocuments(1L);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).getFileName()).isEqualTo("contrat.pdf");
    }

    @Test
    @DisplayName("listDocuments - doit retourner une liste vide si aucun document")
    void listDocuments_shouldReturnEmptyList_whenNoDocuments() {
        // Arrange
        when(creditFolderRepository.existsById(1L)).thenReturn(true);
        when(documentFolderRepository.findByFolderId(1L)).thenReturn(List.of());

        // Act
        List<DocumentResponse> result = documentService.listDocuments(1L);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("listDocuments - doit lancer ResourceNotFoundException si dossier introuvable")
    void listDocuments_shouldThrowResourceNotFoundException_whenFolderNotFound() {
        // Arrange
        when(creditFolderRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> documentService.listDocuments(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ──────────────────────────────────────────
    //  deleteDocument
    // ──────────────────────────────────────────

    @Test
    @DisplayName("deleteDocument - doit supprimer le fichier et la métadonnée en DB")
    void deleteDocument_shouldDeleteFileAndRecord() {
        // Arrange
        when(creditFolderRepository.existsById(1L)).thenReturn(true);
        when(documentFolderRepository.findById(1L)).thenReturn(Optional.of(savedDoc));
        doNothing().when(storageService).delete(anyString());

        // Act
        documentService.deleteDocument(1L, 1L);

        // Assert
        verify(storageService).delete("1/uuid_contrat.pdf");
        verify(documentFolderRepository).delete(savedDoc);
    }

    @Test
    @DisplayName("deleteDocument - doit lancer ResourceNotFoundException si dossier introuvable")
    void deleteDocument_shouldThrowResourceNotFoundException_whenFolderNotFound() {
        // Arrange
        when(creditFolderRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> documentService.deleteDocument(99L, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(storageService, never()).delete(any());
        verify(documentFolderRepository, never()).delete(any(DocumentFolder.class));
    }

    @Test
    @DisplayName("deleteDocument - doit lancer ResourceNotFoundException si document introuvable")
    void deleteDocument_shouldThrowResourceNotFoundException_whenDocumentNotFound() {
        // Arrange
        when(creditFolderRepository.existsById(1L)).thenReturn(true);
        when(documentFolderRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> documentService.deleteDocument(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(storageService, never()).delete(any());
    }

    @Test
    @DisplayName("deleteDocument - doit retourner 404 si le document n'appartient pas au dossier")
    void deleteDocument_shouldThrowResourceNotFoundException_whenDocumentBelongsToAnotherFolder() {
        // Arrange
        CreditFolder otherFolder = CreditFolder.builder().id(2L).clientId(2L)
                .typeCredit(CreditType.AUTO).folderStatus(FolderStatus.DRAFT)
                .step1Complete(false).step2Complete(false).step3Complete(false)
                .creationDate(LocalDateTime.now()).lastUpdateDate(LocalDateTime.now())
                .build();
        DocumentFolder docOfOther = DocumentFolder.builder()
                .id(5L).folder(otherFolder).fileName("other.pdf")
                .storagePath("2/uuid_other.pdf")
                .uploadDate(LocalDateTime.now())
                .build();

        when(creditFolderRepository.existsById(1L)).thenReturn(true);
        when(documentFolderRepository.findById(5L)).thenReturn(Optional.of(docOfOther));

        // Act & Assert
        assertThatThrownBy(() -> documentService.deleteDocument(1L, 5L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("5");

        verify(storageService, never()).delete(any());
    }
}
