package com.realproject.aicoach.storage;

import com.realproject.aicoach.properties.StorageProperties;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.UUID;

@Service
public class LocalFileStorageServiceImpl implements FileStorageService {
    private final Path rootPath;

    public LocalFileStorageServiceImpl(StorageProperties properties) {
        this.rootPath = Paths.get(properties.documentPath())
                .toAbsolutePath()
                .normalize();
    }
    @Override
    public String save(MultipartFile file) throws IOException {
        Files.createDirectories(rootPath);

        String originalName = StringUtils.cleanPath(
                Objects.requireNonNull(file.getOriginalFilename()));
        String extension = StringUtils.getFilenameExtension(originalName);
        String serverName = UUID.randomUUID() +
                (extension == null ? "" : "." + extension.toLowerCase());

        Path target = rootPath.resolve(serverName).normalize();
        if (!target.startsWith(rootPath)) {
            throw new IOException("invalid storage path");
        }

        file.transferTo(target);
        return serverName;
    }

    @Override
    public Path load(String storagePath) {
        Path resolved = rootPath.resolve(storagePath).normalize();
        if (!resolved.startsWith(rootPath)) {
            throw new IllegalArgumentException("invalid storage path");
        }
        return resolved;
    }

    @Override
    public void delete(String storagePath) throws IOException {
        Files.deleteIfExists(load(storagePath));
    }
}
