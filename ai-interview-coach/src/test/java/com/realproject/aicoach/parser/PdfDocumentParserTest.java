package com.realproject.aicoach.parser;

import com.realproject.aicoach.knowledge.parser.impl.PdfDocumentParser;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfDocumentParserTest {

    private final PdfDocumentParser parser = new PdfDocumentParser();

    @TempDir
    Path tempDir;

    @Test
    void supportsPdfFiles() {
        assertTrue(parser.supports("pdf"));
        assertTrue(parser.supports("PDF"));
        assertFalse(parser.supports("txt"));
    }

    @Test
    void extractsTextFromPdf() throws Exception {
        Path pdfPath = tempDir.resolve("spring-ai.pdf");

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream =
                         new PDPageContentStream(document, page)) {
                contentStream.beginText();
                contentStream.setFont(
                        new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                        12
                );
                contentStream.newLineAtOffset(72, 720);
                contentStream.showText("Spring AI document parsing");
                contentStream.endText();
            }

            document.save(pdfPath.toFile());
        }

        String content = parser.parse(pdfPath);

        assertTrue(content.contains("Spring AI document parsing"));
    }
}
