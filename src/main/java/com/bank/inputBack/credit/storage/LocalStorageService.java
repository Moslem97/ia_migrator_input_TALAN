package com.bank.inputBack.credit.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class LocalStorageService implements StorageService {

    private final Path rootLocation;

    public LocalStorageService(@Value("${app.storage.upload-dir}") String uploadDir) {
        this.rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public String store(Long dossierId, MultipartFile file) {
        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "file");

        if (originalFilename.contains("..")) {
            throw new IllegalArgumentException("Nom de fichier invalide : " + originalFilename);
        }

        
        Path dossierDir = rootLocation.resolve(String.valueOf(dossierId));
        try {
            Files.createDirectories(dossierDir);
            String uniqueName = UUID.randomUUID() + "_" + originalFilename;
            Path destination = dossierDir.resolve(uniqueName);
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            // Return relative path for portability
            return rootLocation.relativize(destination).toString().replace("\\", "/");
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de stocker le fichier : " + originalFilename, e);
        }
    }

    @Override
    public void delete(String relativePath) {
        Path target = rootLocation.resolve(relativePath).normalize();
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de supprimer le fichier : " + relativePath, e);
        }
    }
}
