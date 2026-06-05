package com.collaborative.whiteboard.service;

import com.collaborative.whiteboard.config.AppProperties;
import com.collaborative.whiteboard.exception.NotFoundException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private static final Set<String> ALLOWED_EXT = Set.of(".png", ".jpg", ".jpeg", ".gif", ".webp");

    private final AppProperties appProperties;
    private Path root;

    @PostConstruct
    void init() throws IOException {
        root = Paths.get(appProperties.getUploadDir()).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public String storeImage(MultipartFile file) throws IOException {
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = extension(original).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXT.contains(ext)) {
            throw new IllegalArgumentException("Only image uploads are allowed: " + ALLOWED_EXT);
        }
        String stored = UUID.randomUUID() + ext;
        Path target = root.resolve(stored).normalize();
        if (!target.startsWith(root)) {
            throw new IllegalArgumentException("Invalid path");
        }
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return stored;
    }

    public Resource loadAsResource(String filename) {
        try {
            Path p = root.resolve(filename).normalize();
            if (!p.startsWith(root) || !Files.exists(p) || !Files.isRegularFile(p)) {
                throw new NotFoundException("File not found");
            }
            return new UrlResource(p.toUri());
        } catch (MalformedURLException e) {
            throw new NotFoundException("File not found");
        }
    }

    private static String extension(String name) {
        int i = name.lastIndexOf('.');
        return i < 0 ? "" : name.substring(i);
    }
}
