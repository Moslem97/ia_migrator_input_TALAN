package com.bank.inputBack.credit.repository;

import com.bank.inputBack.credit.entity.DocumentFolder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentFolderRepository extends JpaRepository<DocumentFolder, Long> {

    List<DocumentFolder> findByDossierId(Long dossierId);
}
