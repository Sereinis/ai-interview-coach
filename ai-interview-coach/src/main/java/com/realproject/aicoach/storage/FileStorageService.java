package com.realproject.aicoach.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

public interface FileStorageService {

    String save(MultipartFile file) throws IOException;

    Path load(String storagePath);

    void delete(String storagePath) throws IOException;
}