package com.realproject.aicoach.parser;

import com.realproject.aicoach.knowledge.parser.impl.TextDocumentParser;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextDocumentParserTest {

    private final TextDocumentParser parser = new TextDocumentParser();

    @Test
    void supportsTextAndMarkdownFiles() {
        assertTrue(parser.supports("txt"));
        assertTrue(parser.supports("MD"));
        assertFalse(parser.supports("pdf"));
    }

    @Test
    void readsUtf8Text() throws Exception {
        Path file = Files.createTempFile("document-parser-", ".md");
        try {
            String expected = "# Spring AI\n中文内容";
            Files.writeString(file, expected, StandardCharsets.UTF_8);

            assertEquals(expected, parser.parse(file));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
