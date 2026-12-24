package com.example.library.service;

import com.example.library.exception.FileStorageException;
import com.example.library.exception.InvalidFileException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png");

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.upload.dir:uploads/books}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public String storeCoverImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File ảnh bìa không được để trống");
        }

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "" : file.getOriginalFilename()
        );
        String extension = getExtension(originalName).toLowerCase(Locale.ROOT);
        String contentType = file.getContentType() == null
                ? ""
                : file.getContentType().toLowerCase(Locale.ROOT);

        if (!ALLOWED_EXTENSIONS.contains(extension) || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new InvalidFileException("Chỉ chấp nhận file ảnh định dạng JPG hoặc PNG");
        }

        try {
            Files.createDirectories(this.uploadRoot);
            String storedFilename = UUID.randomUUID() + "." + extension;
            Path targetPath = this.uploadRoot.resolve(storedFilename).normalize();

            if (!targetPath.startsWith(this.uploadRoot)) {
                throw new InvalidFileException("Tên file không hợp lệ");
            }

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

            return storedFilename;
        } catch (IOException ex) {
            throw new FileStorageException("Không thể lưu file ảnh bìa", ex);
        }
    }

    public Resource loadAsResource(String filename) {
        try {
            Path filePath = this.uploadRoot.resolve(filename).normalize();
            if (!filePath.startsWith(this.uploadRoot)) {
                throw new InvalidFileException("Đường dẫn file không hợp lệ");
            }

            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new FileStorageException("Không thể đọc file ảnh bìa trên hệ thống", null);
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new FileStorageException("Đường dẫn file ảnh bìa không hợp lệ", ex);
        }
    }

    public void deleteQuietly(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }
        try {
            Path filePath = this.uploadRoot.resolve(filename).normalize();
            if (filePath.startsWith(this.uploadRoot)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException ignored) {
        }
    }

    private String getExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex + 1);
    }

}