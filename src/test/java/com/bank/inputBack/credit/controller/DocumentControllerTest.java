package com.bank.inputBack.credit.controller;

import com.bank.inputBack.auth.service.jwt.UserService;
import com.bank.inputBack.auth.utils.JwtUtil;
import com.bank.inputBack.common.exception.ResourceNotFoundException;
import com.bank.inputBack.credit.dto.DocumentResponse;
import com.bank.inputBack.credit.service.IDocumentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DocumentController.class)
@AutoConfigureMockMvc(addFilters = false)
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IDocumentService documentService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private DocumentResponse doc1;
    private DocumentResponse doc2;

    @BeforeEach
    void setUp() {
        doc1 = DocumentResponse.builder()
                .id(1L)
                .fileName("contrat.pdf")
                .storagePath("1/uuid1_contrat.pdf")
                .uploadDate(LocalDateTime.of(2026, 3, 4, 9, 0))
                .build();

        doc2 = DocumentResponse.builder()
                .id(2L)
                .fileName("piece_identite.jpg")
                .storagePath("1/uuid2_piece_identite.jpg")
                .uploadDate(LocalDateTime.of(2026, 3, 4, 9, 5))
                .build();
    }

    // ─────────────────────────────────────────────
    //  POST /api/dossiers-credit/{id}/documents
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("POST /{id}/documents - doit retourner 201 et la liste des documents uploadés")
    void upload_shouldReturn201_withUploadedDocuments() throws Exception {
        // Arrange
        MockMultipartFile file1 = new MockMultipartFile(
                "files", "contrat.pdf", MediaType.APPLICATION_PDF_VALUE, "pdf-content".getBytes());
        MockMultipartFile file2 = new MockMultipartFile(
                "files", "piece_identite.jpg", MediaType.IMAGE_JPEG_VALUE, "jpg-content".getBytes());

        when(documentService.uploadDocuments(eq(1L), anyList()))
                .thenReturn(List.of(doc1, doc2));

        // Act & Assert
        mockMvc.perform(multipart("/api/dossiers-credit/1/documents")
                        .file(file1)
                        .file(file2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].fileName").value("contrat.pdf"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].fileName").value("piece_identite.jpg"));
    }

    @Test
    @DisplayName("POST /{id}/documents - doit retourner 201 avec un seul fichier")
    void upload_shouldReturn201_withSingleFile() throws Exception {
        // Arrange
        MockMultipartFile file = new MockMultipartFile(
                "files", "contrat.pdf", MediaType.APPLICATION_PDF_VALUE, "pdf-content".getBytes());

        when(documentService.uploadDocuments(eq(1L), anyList()))
                .thenReturn(List.of(doc1));

        // Act & Assert
        mockMvc.perform(multipart("/api/dossiers-credit/1/documents").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fileName").value("contrat.pdf"));
    }

    @Test
    @DisplayName("POST /{id}/documents - doit retourner 404 si dossier introuvable")
    void upload_shouldReturn404_whenFolderNotFound() throws Exception {
        // Arrange
        MockMultipartFile file = new MockMultipartFile(
                "files", "doc.pdf", MediaType.APPLICATION_PDF_VALUE, "content".getBytes());

        when(documentService.uploadDocuments(eq(99L), anyList()))
                .thenThrow(new ResourceNotFoundException("Dossier crédit introuvable avec l'id : 99"));

        // Act & Assert
        mockMvc.perform(multipart("/api/dossiers-credit/99/documents").file(file))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    // ─────────────────────────────────────────────
    //  GET /api/dossiers-credit/{id}/documents
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /{id}/documents - doit retourner 200 et la liste des documents")
    void list_shouldReturn200_withDocumentList() throws Exception {
        // Arrange
        when(documentService.listDocuments(1L)).thenReturn(List.of(doc1, doc2));

        // Act & Assert
        mockMvc.perform(get("/api/dossiers-credit/1/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].storagePath").value("1/uuid1_contrat.pdf"))
                .andExpect(jsonPath("$[1].id").value(2L));
    }

    @Test
    @DisplayName("GET /{id}/documents - doit retourner une liste vide si aucun document")
    void list_shouldReturn200_withEmptyList() throws Exception {
        // Arrange
        when(documentService.listDocuments(1L)).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/dossiers-credit/1/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /{id}/documents - doit retourner 404 si dossier introuvable")
    void list_shouldReturn404_whenFolderNotFound() throws Exception {
        // Arrange
        when(documentService.listDocuments(99L))
                .thenThrow(new ResourceNotFoundException("Dossier crédit introuvable avec l'id : 99"));

        // Act & Assert
        mockMvc.perform(get("/api/dossiers-credit/99/documents"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ─────────────────────────────────────────────
    //  DELETE /api/dossiers-credit/{id}/documents/{docId}
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("DELETE /{id}/documents/{docId} - doit retourner 204 si suppression réussie")
    void delete_shouldReturn204_whenDeleteSucceeds() throws Exception {
        // Arrange
        doNothing().when(documentService).deleteDocument(1L, 1L);

        // Act & Assert
        mockMvc.perform(delete("/api/dossiers-credit/1/documents/1"))
                .andExpect(status().isNoContent());

        verify(documentService).deleteDocument(1L, 1L);
    }

    @Test
    @DisplayName("DELETE /{id}/documents/{docId} - doit retourner 404 si dossier introuvable")
    void delete_shouldReturn404_whenFolderNotFound() throws Exception {
        // Arrange
        doThrow(new ResourceNotFoundException("Dossier crédit introuvable avec l'id : 99"))
                .when(documentService).deleteDocument(99L, 1L);

        // Act & Assert
        mockMvc.perform(delete("/api/dossiers-credit/99/documents/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    @Test
    @DisplayName("DELETE /{id}/documents/{docId} - doit retourner 404 si document introuvable")
    void delete_shouldReturn404_whenDocumentNotFound() throws Exception {
        // Arrange
        doThrow(new ResourceNotFoundException("Document introuvable avec l'id : 99"))
                .when(documentService).deleteDocument(1L, 99L);

        // Act & Assert
        mockMvc.perform(delete("/api/dossiers-credit/1/documents/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }
}
