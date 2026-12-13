package com.mobility.transport.assignment;

import com.mobility.transport.common.InvalidRequestException;
import com.mobility.transport.config.StorageConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final Set<String> IMAGE_TYPES = Set.of("image/png", "image/jpeg");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("png", "jpg", "jpeg");

    private final StorageConfig storageConfig;

    public StoredFile store(MultipartFile file, AttachmentType type) {
        if (file == null || file.isEmpty()) {
            throw new InvalidRequestException("El archivo es obligatorio");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidRequestException("El archivo supera el límite de 10 MB");
        }
        validateType(file, type);
        String originalName = file.getOriginalFilename();
        String extension = extensionOf(originalName);
        String storageName = UUID.randomUUID() + "." + extension;
        try {
            Path destination = storageConfig.storagePath().resolve(storageName);
            Files.copy(file.getInputStream(), destination);
            return new StoredFile(storageName, originalName, file.getContentType(), file.getSize());
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo almacenar el archivo", exception);
        }
    }

    private void validateType(MultipartFile file, AttachmentType type) {
        String contentType = file.getContentType();
        String extension = extensionOf(file.getOriginalFilename());
        if (type == AttachmentType.PDF
                && (!"application/pdf".equals(contentType) || !"pdf".equals(extension))) {
            throw new InvalidRequestException("Solo se permiten archivos PDF");
        }
        if (type == AttachmentType.IMAGE
                && (!IMAGE_TYPES.contains(contentType) || !IMAGE_EXTENSIONS.contains(extension))) {
            throw new InvalidRequestException("Solo se permiten imágenes PNG o JPG");
        }
    }

    private String extensionOf(String name) {
        if (name == null) {
            return "";
        }
        int separator = name.lastIndexOf('.');
        return separator < 0 ? "" : name.substring(separator + 1).toLowerCase(Locale.ROOT);
    }
}

