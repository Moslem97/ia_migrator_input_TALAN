package com.bank.inputBack.credit.repository;

import com.bank.inputBack.credit.entity.CreditFolder;
import com.bank.inputBack.credit.enums.CreditType;
import com.bank.inputBack.credit.enums.FolderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditFolderRepository extends JpaRepository<CreditFolder, Long> {

    List<CreditFolder> findByClientId(Long clientId);

    List<CreditFolder> findByFolderStatus(FolderStatus folderStatus);

    List<CreditFolder> findByTypeCredit(CreditType typeCredit);

    List<CreditFolder> findByClientIdAndFolderStatus(Long clientId, FolderStatus folderStatus);

    List<CreditFolder> findByFolderStatusNotIn(List<FolderStatus> statuses);
}
