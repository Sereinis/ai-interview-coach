package com.realproject.aicoach.service;

import com.realproject.aicoach.entity.KnowledgeDocument;
import com.realproject.aicoach.entity.KnowledgeDocumentChunk;
import com.realproject.aicoach.chunk.TextChunker;
import com.realproject.aicoach.mapper.KnowledgeDocumentMapper;
import com.realproject.aicoach.mapper.KnowledgeDocumentChunkMapper;
import com.realproject.aicoach.parser.Impl.TextDocumentParser;
import org.springframework.ai.embedding.EmbeddingModel;
import com.realproject.aicoach.service.Impl.KnowledgeDocumentService;
import com.realproject.aicoach.storage.FileStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class KnowledgeDocumentServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void uploadsParsesAndCreatesDocumentMetadata() throws Exception {
        RecordingMapper mapper = new RecordingMapper();
        RecordingStorage storage = new RecordingStorage(tempDir);
        KnowledgeDocumentService service = new KnowledgeDocumentService(
                mapper, storage, List.of(new TextDocumentParser()),
                new RecordingChunkMapper(), new TextChunker(500, 50),
                testEmbeddingService());
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "spring-ai.md",
                "text/markdown",
                "Spring AI notes".getBytes(StandardCharsets.UTF_8));

        KnowledgeDocument result = service.upload(file);

        assertEquals("spring-ai", result.getTitle());
        assertEquals("MARKDOWN", result.getSourceType());
        assertEquals("spring-ai.md", result.getFileName());
        assertEquals("READY", result.getStatus());
        assertNotNull(result.getStoragePath());
        assertEquals(64, result.getContentHash().length());
        assertTrue(Files.exists(storage.load(result.getStoragePath())));
    }

    @Test
    void rejectsUnsupportedFileBeforeSaving() {
        RecordingStorage storage = new RecordingStorage(tempDir);
        KnowledgeDocumentService service = new KnowledgeDocumentService(
                new RecordingMapper(), storage, List.of(new TextDocumentParser()),
                new RecordingChunkMapper(), new TextChunker(500, 50),
                testEmbeddingService());
        MockMultipartFile file = new MockMultipartFile(
                "file", "image.png", "image/png", new byte[]{1});

        assertThrows(IllegalArgumentException.class, () -> service.upload(file));
        assertFalse(storage.saveCalled);
    }

    @Test
    void deletesSavedFileWhenNoTextCanBeExtracted() {
        RecordingStorage storage = new RecordingStorage(tempDir);
        KnowledgeDocumentService service = new KnowledgeDocumentService(
                new RecordingMapper(), storage, List.of(new TextDocumentParser()),
                new RecordingChunkMapper(), new TextChunker(500, 50),
                testEmbeddingService());
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.txt", "text/plain", new byte[0]);

        assertThrows(IllegalArgumentException.class, () -> service.upload(file));
        assertFalse(storage.saveCalled);
    }

    @Test
    void deletesSavedFileWhenParserReturnsBlankText() {
        RecordingStorage storage = new RecordingStorage(tempDir);
        KnowledgeDocumentService service = new KnowledgeDocumentService(
                new RecordingMapper(), storage, List.of(new TextDocumentParser()),
                new RecordingChunkMapper(), new TextChunker(500, 50),
                testEmbeddingService());
        MockMultipartFile file = new MockMultipartFile(
                "file", "blank.txt", "text/plain", "   ".getBytes(StandardCharsets.UTF_8));

        assertThrows(IllegalArgumentException.class, () -> service.upload(file));
        assertTrue(storage.deleteCalled);
        assertFalse(Files.exists(storage.savedPath));
    }

    private static class RecordingMapper implements KnowledgeDocumentMapper {

        @Override
        public List<KnowledgeDocument> findAll() {
            throw new UnsupportedOperationException();
        }

        @Override
        public KnowledgeDocument findById(Long id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int update(KnowledgeDocument knowledgeDocument) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void deleteById(Long id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public KnowledgeDocument insertAndReturn(KnowledgeDocument knowledgeDocument) {
            knowledgeDocument.setId(1L);
            return knowledgeDocument;
        }
    }

    private static EmbeddingService testEmbeddingService() {
        EmbeddingModel model = mock(EmbeddingModel.class);
        when(model.embed(org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(new float[1024]);
        return new EmbeddingService(model);
    }

    private static class RecordingChunkMapper implements KnowledgeDocumentChunkMapper {
        @Override
        public int insertBatch(List<KnowledgeDocumentChunk> chunks) {
            return chunks.size();
        }

        @Override
        public List<KnowledgeDocumentChunk> findByDocumentId(Long documentId) {
            return List.of();
        }

        @Override
        public List<com.realproject.aicoach.dto.KnowledgeSearchResult> searchSimilar(String embedding, int topK, double minScore) {
            return List.of();
        }

    }

    private static class RecordingStorage implements FileStorageService {

        private final Path root;
        private boolean saveCalled;
        private boolean deleteCalled;
        private Path savedPath;

        private RecordingStorage(Path root) {
            this.root = root;
        }

        @Override
        public String save(org.springframework.web.multipart.MultipartFile file) throws IOException {
            saveCalled = true;
            savedPath = root.resolve("saved-file");
            file.transferTo(savedPath);
            return savedPath.getFileName().toString();
        }

        @Override
        public Path load(String storagePath) {
            return root.resolve(storagePath);
        }

        @Override
        public void delete(String storagePath) throws IOException {
            deleteCalled = true;
            Files.deleteIfExists(load(storagePath));
        }
    }
}
