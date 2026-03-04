package com.bank.inputBack.credit.controller;

import com.bank.inputBack.auth.service.jwt.UserService;
import com.bank.inputBack.auth.utils.JwtUtil;
import com.bank.inputBack.common.exception.ResourceNotFoundException;
import com.bank.inputBack.credit.dto.CreditFolderIdResponse;
import com.bank.inputBack.credit.dto.CreditFolderRequest;
import com.bank.inputBack.credit.dto.CreditFolderResponse;
import com.bank.inputBack.credit.dto.CreditFolderStep1Request;
import com.bank.inputBack.credit.dto.CreditFolderStep2Request;
import com.bank.inputBack.credit.enums.CreditType;
import com.bank.inputBack.credit.enums.FolderStatus;
import com.bank.inputBack.credit.service.ICreditFolderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CreditFolderController.class)
@AutoConfigureMockMvc(addFilters = false)
class CreditFolderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ICreditFolderService creditFolderService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private CreditFolderRequest validRequest;
    private CreditFolderResponse sampleResponse;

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

        sampleResponse = CreditFolderResponse.builder()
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

    // ─────────────────────────────────────────────
    //  POST /api/dossiers-credit
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/dossiers-credit - doit retourner 201 et l'id du dossier créé")
    void createDraft_shouldReturn201_withId() throws Exception {
        // Arrange
        when(creditFolderService.createDraft(any(CreditFolderRequest.class)))
                .thenReturn(CreditFolderIdResponse.builder().id(1L).build());

        // Act & Assert
        mockMvc.perform(post("/api/dossiers-credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("POST /api/dossiers-credit - doit retourner 400 si clientId manquant")
    void createDraft_shouldReturn400_whenClientIdMissing() throws Exception {
        // Arrange
        CreditFolderRequest invalidRequest = CreditFolderRequest.builder()
                .typeCredit(CreditType.AUTO)
                .build(); // clientId null

        // Act & Assert
        mockMvc.perform(post("/api/dossiers-credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/dossiers-credit - doit retourner 400 si typeCredit manquant")
    void createDraft_shouldReturn400_whenTypeCreditMissing() throws Exception {
        // Arrange
        CreditFolderRequest invalidRequest = CreditFolderRequest.builder()
                .clientId(1L)
                .build(); // typeCredit null

        // Act & Assert
        mockMvc.perform(post("/api/dossiers-credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    // ─────────────────────────────────────────────
    //  GET /api/dossiers-credit
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/dossiers-credit - doit retourner 200 et la liste des dossiers")
    void findAll_shouldReturn200_withList() throws Exception {
        // Arrange
        when(creditFolderService.findAll()).thenReturn(List.of(sampleResponse));

        // Act & Assert
        mockMvc.perform(get("/api/dossiers-credit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].typeCredit").value("PERSONAL"))
                .andExpect(jsonPath("$[0].folderStatus").value("DRAFT"))
                .andExpect(jsonPath("$[0].clientId").value(1L));
    }

    @Test
    @DisplayName("GET /api/dossiers-credit - doit retourner une liste vide si aucun dossier")
    void findAll_shouldReturn200_withEmptyList() throws Exception {
        // Arrange
        when(creditFolderService.findAll()).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/dossiers-credit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ─────────────────────────────────────────────
    //  GET /api/dossiers-credit/{id}
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/dossiers-credit/{id} - doit retourner 200 et le détail du dossier")
    void findById_shouldReturn200_withDetail() throws Exception {
        // Arrange
        when(creditFolderService.findById(eq(1L))).thenReturn(sampleResponse);

        // Act & Assert
        mockMvc.perform(get("/api/dossiers-credit/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.typeCredit").value("PERSONAL"))
                .andExpect(jsonPath("$.folderStatus").value("DRAFT"))
                .andExpect(jsonPath("$.agency").value("Agence Tunis"))
                .andExpect(jsonPath("$.clientId").value(1L))
                .andExpect(jsonPath("$.durationInMonths").value(48))
                .andExpect(jsonPath("$.step1Complete").value(false));
    }

    @Test
    @DisplayName("GET /api/dossiers-credit/{id} - doit retourner 404 si dossier introuvable")
    void findById_shouldReturn404_whenNotFound() throws Exception {
        // Arrange
        when(creditFolderService.findById(eq(99L)))
                .thenThrow(new ResourceNotFoundException("Dossier crédit introuvable avec l'id : 99"));

        // Act & Assert
        mockMvc.perform(get("/api/dossiers-credit/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    // ─────────────────────────────────────────────
    //  PUT /api/dossiers-credit/{id}/etape1
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("PUT /api/dossiers-credit/{id}/etape1 - doit retourner 200 et step1Complete à true")
    void completeStep1_shouldReturn200_withStep1CompleteTrue() throws Exception {
        // Arrange
        CreditFolderStep1Request step1Request = CreditFolderStep1Request.builder()
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .build();

        CreditFolderResponse step1Response = sampleResponse.toBuilder()
                .step1Complete(true)
                .build();

        when(creditFolderService.completeStep1(eq(1L), any(CreditFolderStep1Request.class)))
                .thenReturn(step1Response);

        // Act & Assert
        mockMvc.perform(put("/api/dossiers-credit/1/etape1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(step1Request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.step1Complete").value(true))
                .andExpect(jsonPath("$.clientId").value(1L))
                .andExpect(jsonPath("$.typeCredit").value("PERSONAL"));
    }

    @Test
    @DisplayName("PUT /api/dossiers-credit/{id}/etape1 - doit retourner 400 si clientId manquant")
    void completeStep1_shouldReturn400_whenClientIdMissing() throws Exception {
        // Arrange
        CreditFolderStep1Request invalidRequest = CreditFolderStep1Request.builder()
                .typeCredit(CreditType.AUTO)
                .build(); // clientId null

        // Act & Assert
        mockMvc.perform(put("/api/dossiers-credit/1/etape1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/dossiers-credit/{id}/etape1 - doit retourner 400 si typeCredit manquant")
    void completeStep1_shouldReturn400_whenTypeCreditMissing() throws Exception {
        // Arrange
        CreditFolderStep1Request invalidRequest = CreditFolderStep1Request.builder()
                .clientId(1L)
                .build(); // typeCredit null

        // Act & Assert
        mockMvc.perform(put("/api/dossiers-credit/1/etape1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/dossiers-credit/{id}/etape1 - doit retourner 404 si dossier introuvable")
    void completeStep1_shouldReturn404_whenFolderNotFound() throws Exception {
        // Arrange
        CreditFolderStep1Request step1Request = CreditFolderStep1Request.builder()
                .clientId(1L)
                .typeCredit(CreditType.PERSONAL)
                .build();

        when(creditFolderService.completeStep1(eq(99L), any(CreditFolderStep1Request.class)))
                .thenThrow(new ResourceNotFoundException("Dossier crédit introuvable avec l'id : 99"));

        // Act & Assert
        mockMvc.perform(put("/api/dossiers-credit/99/etape1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(step1Request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    // ─────────────────────────────────────────────
    //  PUT /api/dossiers-credit/{id}/etape2
    // ─────────────────────────────────────────────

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
    @DisplayName("PUT /api/dossiers-credit/{id}/etape2 - doit retourner 200 et step2Complete à true")
    void completeStep2_shouldReturn200_withStep2CompleteTrue() throws Exception {
        // Arrange
        CreditFolderResponse step2Response = sampleResponse.toBuilder()
                .step1Complete(true)
                .step2Complete(true)
                .requestedAmount(new BigDecimal("15000.000"))
                .durationInMonths(48)
                .build();

        when(creditFolderService.completeStep2(eq(1L), any(CreditFolderStep2Request.class)))
                .thenReturn(step2Response);

        // Act & Assert
        mockMvc.perform(put("/api/dossiers-credit/1/etape2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validStep2Request())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.step2Complete").value(true))
                .andExpect(jsonPath("$.requestedAmount").value(15000.000))
                .andExpect(jsonPath("$.durationInMonths").value(48));
    }

    @Test
    @DisplayName("PUT /api/dossiers-credit/{id}/etape2 - doit retourner 400 si requestedAmount est négatif")
    void completeStep2_shouldReturn400_whenRequestedAmountNegative() throws Exception {
        // Arrange
        CreditFolderStep2Request invalid = validStep2Request().toBuilder()
                .requestedAmount(new BigDecimal("-1"))
                .build();

        // Act & Assert
        mockMvc.perform(put("/api/dossiers-credit/1/etape2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/dossiers-credit/{id}/etape2 - doit retourner 400 si requestedAmount manquant")
    void completeStep2_shouldReturn400_whenRequestedAmountMissing() throws Exception {
        // Arrange
        CreditFolderStep2Request invalid = validStep2Request().toBuilder()
                .requestedAmount(null)
                .build();

        // Act & Assert
        mockMvc.perform(put("/api/dossiers-credit/1/etape2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/dossiers-credit/{id}/etape2 - doit retourner 400 si durationInMonths négatif")
    void completeStep2_shouldReturn400_whenDurationNegative() throws Exception {
        // Arrange
        CreditFolderStep2Request invalid = validStep2Request().toBuilder()
                .durationInMonths(-1)
                .build();

        // Act & Assert
        mockMvc.perform(put("/api/dossiers-credit/1/etape2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/dossiers-credit/{id}/etape2 - doit retourner 400 si netMonthlyIncome négatif")
    void completeStep2_shouldReturn400_whenNetMonthlyIncomeNegative() throws Exception {
        // Arrange
        CreditFolderStep2Request invalid = validStep2Request().toBuilder()
                .netMonthlyIncome(new BigDecimal("-100"))
                .build();

        // Act & Assert
        mockMvc.perform(put("/api/dossiers-credit/1/etape2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/dossiers-credit/{id}/etape2 - doit retourner 404 si dossier introuvable")
    void completeStep2_shouldReturn404_whenFolderNotFound() throws Exception {
        // Arrange
        when(creditFolderService.completeStep2(eq(99L), any(CreditFolderStep2Request.class)))
                .thenThrow(new ResourceNotFoundException("Dossier crédit introuvable avec l'id : 99"));

        // Act & Assert
        mockMvc.perform(put("/api/dossiers-credit/99/etape2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validStep2Request())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    // ─────────────────────────────────────────────
    //  POST /api/dossiers-credit/{id}/soumettre
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/dossiers-credit/{id}/soumettre - doit retourner 200 et le dossier avec statut SUBMITTED")
    void submitFolder_shouldReturn200_withSubmittedStatus() throws Exception {
        // Arrange
        CreditFolderResponse submittedResponse = sampleResponse.toBuilder()
                .step1Complete(true)
                .step2Complete(true)
                .step3Complete(true)
                .folderStatus(FolderStatus.SUBMITTED)
                .build();

        when(creditFolderService.submitFolder(eq(1L))).thenReturn(submittedResponse);

        // Act & Assert
        mockMvc.perform(post("/api/dossiers-credit/1/soumettre"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.folderStatus").value("SUBMITTED"))
                .andExpect(jsonPath("$.step1Complete").value(true))
                .andExpect(jsonPath("$.step2Complete").value(true))
                .andExpect(jsonPath("$.step3Complete").value(true));
    }

    @Test
    @DisplayName("POST /api/dossiers-credit/{id}/soumettre - doit retourner 404 si dossier introuvable")
    void submitFolder_shouldReturn404_whenFolderNotFound() throws Exception {
        // Arrange
        when(creditFolderService.submitFolder(eq(99L)))
                .thenThrow(new ResourceNotFoundException("Dossier crédit introuvable avec l'id : 99"));

        // Act & Assert
        mockMvc.perform(post("/api/dossiers-credit/99/soumettre"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    @Test
    @DisplayName("POST /api/dossiers-credit/{id}/soumettre - doit retourner 409 si étapes incomplètes")
    void submitFolder_shouldReturn409_whenStepsIncomplete() throws Exception {
        // Arrange
        when(creditFolderService.submitFolder(eq(1L)))
                .thenThrow(new com.bank.inputBack.common.exception.ConflictException(
                        "Impossible de soumettre : toutes les étapes doivent être complètes"));

        // Act & Assert
        mockMvc.perform(post("/api/dossiers-credit/1/soumettre"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /api/dossiers-credit/{id}/soumettre - doit retourner 409 si aucun document joint")
    void submitFolder_shouldReturn409_whenNoDocuments() throws Exception {
        // Arrange
        when(creditFolderService.submitFolder(eq(1L)))
                .thenThrow(new com.bank.inputBack.common.exception.ConflictException(
                        "Impossible de soumettre : au moins un document est requis"));

        // Act & Assert
        mockMvc.perform(post("/api/dossiers-credit/1/soumettre"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /api/dossiers-credit/{id}/soumettre - doit retourner 409 si le dossier n'est pas en statut DRAFT")
    void submitFolder_shouldReturn409_whenNotDraft() throws Exception {
        // Arrange
        when(creditFolderService.submitFolder(eq(1L)))
                .thenThrow(new com.bank.inputBack.common.exception.ConflictException(
                        "Impossible de soumettre : le dossier n'est pas en statut DRAFT"));

        // Act & Assert
        mockMvc.perform(post("/api/dossiers-credit/1/soumettre"))
                .andExpect(status().isConflict());
    }
}
