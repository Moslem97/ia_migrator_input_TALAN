package com.bank.inputBack.e2e;
 
import com.bank.inputBack.auth.dto.LoginRequest;
import com.bank.inputBack.auth.dto.LoginResponse;
import com.bank.inputBack.auth.dto.SignupRequest;
import com.bank.inputBack.client.dto.ClientRequest;
import com.bank.inputBack.client.dto.ClientResponse;
import com.bank.inputBack.credit.dto.CreditFolderIdResponse;
import com.bank.inputBack.credit.dto.CreditFolderRequest;
import com.bank.inputBack.credit.dto.CreditFolderResponse;
import com.bank.inputBack.credit.dto.CreditFolderStep1Request;
import com.bank.inputBack.credit.dto.CreditFolderStep2Request;
import com.bank.inputBack.credit.enums.CreditType;
import com.bank.inputBack.credit.enums.FolderStatus;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
 
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
 
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;
 
import static org.assertj.core.api.Assertions.assertThat;
 
/**
 * Test End-to-End complet :
 *   1.  Inscription (signup)
 *   2.  Connexion → récupération du JWT
 *   3.  Création d'un client
 *   4.  Liste des clients
 *   5.  Mise à jour d'un client
 *   6.  Recherche par CIN
 *   7.  Création d'un dossier crédit
 *   8.  Liste des dossiers crédit
 *   9.  Détail d'un dossier
 *   10. Étape 1 du dossier
 *   11. Étape 2 du dossier
 *   12. Upload d'un document (déclenche step3Complete)
 *   13. Soumission du dossier
 *   14. Démarrer le traitement
 *   15. Validation du dossier
 *   16. Suppression du client
 *   17. Vérification 404 post-suppression
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.flyway.enabled=false")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class FullE2ETest {
 
    // ── identifiants partagés entre les tests ──────────────────────────────
    private static String  jwtToken;
    private static Long    createdClientId;
    private static Long    createdFolderId;
 
    // ── données de test fixes (uniques par exécution pour éviter les conflits) ─
    private static String USER_EMAIL;
    private static String CLIENT_CIN;
    private static final String USER_PASSWORD = "Password123!";
 
    @BeforeAll
    static void initUniqueTestData() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        USER_EMAIL = "e2e." + suffix + "@test.com";
        CLIENT_CIN = "E2E" + suffix.toUpperCase();
    }
 
    @LocalServerPort
    private int port;
 
    @Autowired
    private TestRestTemplate restTemplate;
 
    // ── helper : construction d'URL ───────────────────────────────────────
    private String url(String path) {
        return "http://localhost:" + port + path;
    }
 
    // ── helper : headers JSON + Bearer token ──────────────────────────────
    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (jwtToken != null) {
            headers.setBearerAuth(jwtToken);
        }
        return headers;
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  1 – INSCRIPTION
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(1)
    @DisplayName("1 - POST /signup/p1 → 201 : création d'un utilisateur")
    void signUp_shouldReturn201() {
        SignupRequest request = new SignupRequest(
                "Dupont", "Jean", USER_EMAIL, USER_PASSWORD, new Date()
        );
 
        ResponseEntity<String> response = restTemplate.postForEntity(
                url("/signup/p1"), request, String.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).containsIgnoringCase("created");
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  2 – CONNEXION
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(2)
    @DisplayName("2 - POST /login/p1 → 200 : récupération du JWT")
    void login_shouldReturnJwtToken() {
        LoginRequest request = new LoginRequest();
        request.setEmail(USER_EMAIL);
        request.setPassword(USER_PASSWORD);
 
        ResponseEntity<LoginResponse> response = restTemplate.postForEntity(
                url("/login/p1"), request, LoginResponse.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getJwtToken()).isNotBlank();
        assertThat(response.getBody().getEmail()).isEqualTo(USER_EMAIL);
 
        jwtToken = response.getBody().getJwtToken();
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  3 – CRÉATION D'UN CLIENT
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(3)
    @DisplayName("3 - POST /api/clients → 201 : création d'un client")
    void createClient_shouldReturn201() {
        ClientRequest request = ClientRequest.builder()
                .nom("Mohamed")
                .prenom("Moslem")
                .cin(CLIENT_CIN)
                .telephone("0600000001")
                .adresse("12 Rue Principale, Casablanca")
                .build();
 
        HttpEntity<ClientRequest> entity = new HttpEntity<>(request, authHeaders());
        ResponseEntity<ClientResponse> response = restTemplate.exchange(
                url("/api/clients"), HttpMethod.POST, entity, ClientResponse.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isPositive();
        assertThat(response.getBody().getCin()).isEqualTo(CLIENT_CIN);
 
        createdClientId = response.getBody().getId();
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  4 – LISTE DES CLIENTS
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(4)
    @DisplayName("4 - GET /api/clients → 200 : liste non vide")
    void getAllClients_shouldReturn200WithNonEmptyList() {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<List<ClientResponse>> response = restTemplate.exchange(
                url("/api/clients"), HttpMethod.GET, entity,
                new ParameterizedTypeReference<>() {});
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotEmpty();
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  5 – MISE À JOUR DU CLIENT
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(5)
    @DisplayName("5 - PUT /api/clients/{id} → 200 : mise à jour du client")
    void updateClient_shouldReturn200() {
        ClientRequest updated = ClientRequest.builder()
                .nom("Benali")
                .prenom("Karim Modifié")
                .cin(CLIENT_CIN)
                .telephone("0600000099")
                .adresse("99 Avenue Mohammed V, Rabat")
                .build();
 
        HttpEntity<ClientRequest> entity = new HttpEntity<>(updated, authHeaders());
        ResponseEntity<ClientResponse> response = restTemplate.exchange(
                url("/api/clients/" + createdClientId), HttpMethod.PUT, entity, ClientResponse.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getPrenom()).isEqualTo("Karim Modifié");
        assertThat(response.getBody().getTelephone()).isEqualTo("0600000099");
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  6 – RECHERCHE PAR CIN
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(6)
    @DisplayName("6 - GET /api/clients/recherche?cin → 200 : client trouvé par CIN")
    void searchByCin_shouldReturn200() {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<ClientResponse> response = restTemplate.exchange(
                url("/api/clients/recherche?cin=" + CLIENT_CIN),
                HttpMethod.GET, entity, ClientResponse.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(createdClientId);
        assertThat(response.getBody().getCin()).isEqualTo(CLIENT_CIN);
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  7 – CRÉATION D'UN DOSSIER CRÉDIT (BROUILLON)
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(7)
    @DisplayName("7 - POST /api/dossiers-credit → 201 : création d'un dossier brouillon")
    void createCreditFolder_shouldReturn201() {
        CreditFolderRequest request = CreditFolderRequest.builder()
                .clientId(createdClientId)
                .typeCredit(CreditType.PERSONAL)
                .agency("Agence Casablanca Centre")
                .requestedAmount(new BigDecimal("150000"))
                .durationInMonths(60)
                .annualRate(new BigDecimal("5.5"))
                .personalContribution(new BigDecimal("10000"))
                .netMonthlyIncome(new BigDecimal("8000"))
                .monthlyCharges(new BigDecimal("1500"))
                .build();
 
        HttpEntity<CreditFolderRequest> entity = new HttpEntity<>(request, authHeaders());
        ResponseEntity<CreditFolderIdResponse> response = restTemplate.exchange(
                url("/api/dossiers-credit"), HttpMethod.POST, entity, CreditFolderIdResponse.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isPositive();
 
        createdFolderId = response.getBody().getId();
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  8 – LISTE DES DOSSIERS CRÉDIT
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(8)
    @DisplayName("8 - GET /api/dossiers-credit → 200 : liste non vide")
    void getAllCreditFolders_shouldReturn200() {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<List<CreditFolderResponse>> response = restTemplate.exchange(
                url("/api/dossiers-credit"), HttpMethod.GET, entity,
                new ParameterizedTypeReference<>() {});
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotEmpty();
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  9 – DÉTAIL D'UN DOSSIER
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(9)
    @DisplayName("9 - GET /api/dossiers-credit/{id} → 200 : détail du dossier")
    void getCreditFolderById_shouldReturn200() {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<CreditFolderResponse> response = restTemplate.exchange(
                url("/api/dossiers-credit/" + createdFolderId),
                HttpMethod.GET, entity, CreditFolderResponse.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(createdFolderId);
        assertThat(response.getBody().getClientId()).isEqualTo(createdClientId);
        assertThat(response.getBody().getFolderStatus()).isEqualTo(FolderStatus.DRAFT);
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  10 – ÉTAPE 1 : type de crédit + client
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(10)
    @DisplayName("10 - PUT /api/dossiers-credit/{id}/etape1 → 200 : étape 1 complétée")
    void completeStep1_shouldReturn200() {
        CreditFolderStep1Request request = CreditFolderStep1Request.builder()
                .clientId(createdClientId)
                .typeCredit(CreditType.PERSONAL)
                .build();
 
        HttpEntity<CreditFolderStep1Request> entity = new HttpEntity<>(request, authHeaders());
        ResponseEntity<CreditFolderResponse> response = restTemplate.exchange(
                url("/api/dossiers-credit/" + createdFolderId + "/etape1"),
                HttpMethod.PUT, entity, CreditFolderResponse.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStep1Complete()).isTrue();
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  11 – ÉTAPE 2 : données financières
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(11)
    @DisplayName("11 - PUT /api/dossiers-credit/{id}/etape2 → 200 : étape 2 complétée")
    void completeStep2_shouldReturn200() {
        CreditFolderStep2Request request = CreditFolderStep2Request.builder()
                .requestedAmount(new BigDecimal("150000"))
                .durationInMonths(60)
                .annualRate(new BigDecimal("5.5"))
                .personalContribution(new BigDecimal("10000"))
                .netMonthlyIncome(new BigDecimal("8000"))
                .monthlyCharges(new BigDecimal("1500"))
                .build();
 
        HttpEntity<CreditFolderStep2Request> entity = new HttpEntity<>(request, authHeaders());
        ResponseEntity<CreditFolderResponse> response = restTemplate.exchange(
                url("/api/dossiers-credit/" + createdFolderId + "/etape2"),
                HttpMethod.PUT, entity, CreditFolderResponse.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStep2Complete()).isTrue();
        assertThat(response.getBody().getRequestedAmount())
                .isEqualByComparingTo(new BigDecimal("150000"));
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  12 – UPLOAD D'UN DOCUMENT (définit step3Complete = true)
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(12)
    @DisplayName("12 - POST /api/dossiers-credit/{id}/documents → 201 : document uploadé")
    void uploadDocument_shouldReturn201() throws Exception {
        ByteArrayResource fileResource = new ByteArrayResource("contenu-test".getBytes()) {
            @Override public String getFilename() { return "contrat.pdf"; }
        };
 
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("files", fileResource);
 
        HttpHeaders headers = authHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
 
        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                url("/api/dossiers-credit/" + createdFolderId + "/documents"),
                HttpMethod.POST, entity, String.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  13 – SOUMETTRE LE DOSSIER
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(13)
    @DisplayName("13 - POST /api/dossiers-credit/{id}/soumettre → 200 : statut SUBMITTED")
    void submitFolder_shouldReturn200() {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<CreditFolderResponse> response = restTemplate.exchange(
                url("/api/dossiers-credit/" + createdFolderId + "/soumettre"),
                HttpMethod.POST, entity, CreditFolderResponse.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFolderStatus()).isEqualTo(FolderStatus.SUBMITTED);
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  14 – DÉMARRER LE TRAITEMENT
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(14)
    @DisplayName("14 - POST /api/dossiers-credit/{id}/demarrer-traitement → 200 : statut IN_PROGRESS")
    void demarrerTraitement_shouldReturn200() {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<CreditFolderResponse> response = restTemplate.exchange(
                url("/api/dossiers-credit/" + createdFolderId + "/demarrer-traitement"),
                HttpMethod.POST, entity, CreditFolderResponse.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFolderStatus()).isEqualTo(FolderStatus.IN_PROGRESS);
    }
 
    // ══════════════════════════════════════════════════════════════════════
    //  15 – VALIDER LE DOSSIER
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(15)
    @DisplayName("15 - POST /api/dossiers-credit/{id}/valider → 200 : statut APPROVED")
    void validerFolder_shouldReturn200() {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<CreditFolderResponse> response = restTemplate.exchange(
                url("/api/dossiers-credit/" + createdFolderId + "/valider"),
                HttpMethod.POST, entity, CreditFolderResponse.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFolderStatus()).isEqualTo(FolderStatus.APPROVED);
    }
 
 /*   // ══════════════════════════════════════════════════════════════════════
    //  16 – SUPPRESSION DU CLIENT
    // ══════════════════════════════════════════════════════════════════════
    @Test
    @Order(16)
    @DisplayName("16 - DELETE /api/clients/{id} → 204 : client supprimé")
    void deleteClient_shouldReturn204() {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<Void> response = restTemplate.exchange(
                url("/api/clients/" + createdClientId),
                HttpMethod.DELETE, entity, Void.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
 
    // ── vérification post-suppression ─────────────────────────────────────
    @Test
    @Order(17)
    @DisplayName("17 - GET /api/clients/recherche?cin → 404 : client introuvable après suppression")
    void searchByCin_shouldReturn404_afterDeletion() {
        HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                url("/api/clients/recherche?cin=" + CLIENT_CIN),
                HttpMethod.GET, entity, String.class);
 
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }*/
}
 