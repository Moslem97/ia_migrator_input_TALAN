package com.bank.inputBack.credit.repository;

import com.bank.inputBack.credit.entity.CreditFolder;
import com.bank.inputBack.credit.enums.CreditType;
import com.bank.inputBack.credit.enums.FolderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditFolderRepository extends JpaRepository<CreditFolder, Long> {

    List<CreditFolder> findByClientId(Long clientId);

    List<CreditFolder> findByStatutDossier(FolderStatus statutDossier);

    List<CreditFolder> findByTypeCredit(CreditType typeCredit);

    List<CreditFolder> findByClientIdAndStatutDossier(Long clientId, FolderStatus statutDossier);
}
