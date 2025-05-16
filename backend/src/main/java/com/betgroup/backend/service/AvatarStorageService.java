package com.betgroup.backend.service;

import com.betgroup.backend.exception_handling.AvatarUploadException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class AvatarStorageService {

    private static final List<String> ALLOWED_TYPES = List.of("image/jpeg", "image/png");
    private static final long MAX_SIZE = 5 * 1024 * 1024; // 5MB
    private static final String UPLOAD_DIR = "uploads/avatars/";

    public String storeAvatar(MultipartFile file, String oldAvatarPath) {
        validate(file);
        deleteAvatar(oldAvatarPath);

        String filename = UUID.randomUUID() + "_" + getOriginalFilename(file);
        Path destination = Paths.get(UPLOAD_DIR, filename);

        try {
            Files.createDirectories(destination.getParent());
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new AvatarUploadException(AvatarUploadException.ErrorCode.SAVE_FAILED);
        }

        return "/" + UPLOAD_DIR + filename;
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AvatarUploadException(AvatarUploadException.ErrorCode.EMPTY_FILE);
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new AvatarUploadException(AvatarUploadException.ErrorCode.INVALID_TYPE);
        }

        if (file.getSize() > MAX_SIZE) {
            throw new AvatarUploadException(AvatarUploadException.ErrorCode.FILE_TOO_LARGE);
        }
    }

    private void deleteAvatar(String avatarUrl) {
        if (avatarUrl == null || avatarUrl.isBlank()) return;

        Path path = Paths.get(avatarUrl.replaceFirst("/", ""));
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            // Логируем, но не выбрасываем — не критично
            log.warn("Не удалось удалить старую аватарку: {}", e.getMessage());
        }
    }

    private String getOriginalFilename(MultipartFile file) {
        return Paths.get(file.getOriginalFilename()).getFileName().toString();
    }
}
