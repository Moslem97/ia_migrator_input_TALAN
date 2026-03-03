package com.bank.inputBack.credit;

import com.bank.inputBack.credit.entity.CreditFolder;
import com.bank.inputBack.credit.enums.CreditType;
import com.bank.inputBack.credit.enums.FolderStatus;
import com.bank.inputBack.credit.repository.CreditFolderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class CreditFolderRepositoryTest {

    @Autowired
    private CreditFolderRepository creditFolderRepository;

    private CreditFolder buildFolder(Long clientId, CreditType type, FolderStatus status) {
        return CreditFolder.builder()
                .clientId(clientId)
                .typeCredit(type)
                .folderStatus(status)
                .agency("Agence Test")
                .requestedAmount(new BigDecimal("10000.000"))
                .durationInMonths(24)
                .annualRate(new BigDecimal("0.0650"))
                .personalContribution(new BigDecimal("1000.000"))
                .netMonthlyIncome(new BigDecimal("3000.000"))
                .monthlyCharges(new BigDecimal("400.000"))
                .build();
    }

    @Test
    @DisplayName("save - doit persister un dossier crédit et lui attribuer un id")
    void save_shouldPersistFolderAndAssignId() {
        // Arrange
        CreditFolder folder = buildFolder(1L, CreditType.PERSONAL, FolderStatus.DRAFT);

        // Act
        CreditFolder saved = creditFolderRepository.save(folder);

        // Assert
        assertThat(saved.getId()).isNotNull().isPositive();
        assertThat(saved.getClientId()).isEqualTo(1L);
        assertThat(saved.getTypeCredit()).isEqualTo(CreditType.PERSONAL);
        assertThat(saved.getFolderStatus()).isEqualTo(FolderStatus.DRAFT);
    }

    @Test
    @DisplayName("findById - doit retourner le dossier quand l'id existe")
    void findById_shouldReturnFolder_whenExists() {
        // Arrange
        CreditFolder saved = creditFolderRepository.save(
                buildFolder(2L, CreditType.AUTO, FolderStatus.DRAFT));

        // Act
        Optional<CreditFolder> result = creditFolderRepository.findById(saved.getId());

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getClientId()).isEqualTo(2L);
        assertThat(result.get().getTypeCredit()).isEqualTo(CreditType.AUTO);
    }

    @Test
    @DisplayName("findById - doit retourner vide quand l'id est inexistant")
    void findById_shouldReturnEmpty_whenNotFound() {
        // Act
        Optional<CreditFolder> result = creditFolderRepository.findById(999L);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findAll - doit retourner tous les dossiers sauvegardés")
    void findAll_shouldReturnAllSavedFolders() {
        // Arrange
        creditFolderRepository.save(buildFolder(1L, CreditType.PERSONAL, FolderStatus.DRAFT));
        creditFolderRepository.save(buildFolder(2L, CreditType.MORTGAGE, FolderStatus.SUBMITTED));

        // Act
        List<CreditFolder> all = creditFolderRepository.findAll();

        // Assert
        assertThat(all).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("findByClientId - doit retourner les dossiers du client correspondant")
    void findByClientId_shouldReturnFolders_forGivenClient() {
        // Arrange
        creditFolderRepository.save(buildFolder(10L, CreditType.PERSONAL, FolderStatus.DRAFT));
        creditFolderRepository.save(buildFolder(10L, CreditType.AUTO, FolderStatus.SUBMITTED));
        creditFolderRepository.save(buildFolder(20L, CreditType.BUSINESS, FolderStatus.DRAFT));

        // Act
        List<CreditFolder> result = creditFolderRepository.findByClientId(10L);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(f -> f.getClientId().equals(10L));
    }

    @Test
    @DisplayName("findByFolderStatus - doit retourner uniquement les dossiers DRAFT")
    void findByFolderStatus_shouldReturnOnlyDraftFolders() {
        // Arrange
        creditFolderRepository.save(buildFolder(1L, CreditType.PERSONAL, FolderStatus.DRAFT));
        creditFolderRepository.save(buildFolder(2L, CreditType.AUTO, FolderStatus.APPROVED));

        // Act
        List<CreditFolder> drafts = creditFolderRepository.findByFolderStatus(FolderStatus.DRAFT);

        // Assert
        assertThat(drafts).isNotEmpty();
        assertThat(drafts).allMatch(f -> f.getFolderStatus() == FolderStatus.DRAFT);
    }
}
