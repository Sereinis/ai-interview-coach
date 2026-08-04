package com.realproject.aicoach.knowledge.parser.impl;

import com.realproject.aicoach.knowledge.parser.DocumentParser;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class TextDocumentParser implements DocumentParser {

    @Override
    public boolean supports(String extension) {
        return "txt".equalsIgnoreCase(extension)
                || "md".equalsIgnoreCase(extension);
    }

    @Override
    public String parse(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }
}
