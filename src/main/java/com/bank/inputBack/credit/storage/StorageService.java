package com.bank.inputBack.credit.storage;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    /**
     * Stores the file under a subfolder named after the dossier id.
     *
     * @return the relative path where the file was stored
     */
    String store(Long dossierId, MultipartFile file);

    /**
     * Deletes the file at the given relative path.
     */
    void delete(String relativePath);
}
