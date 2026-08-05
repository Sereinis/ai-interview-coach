package com.realproject.aicoach.service;

import com.realproject.aicoach.knowledge.entity.KnowledgeDocument;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocumentChunk;
import com.realproject.aicoach.knowledge.chunk.TextChunker;
import com.realproject.aicoach.knowledge.ingestion.KnowledgeDocumentChunkIndexer;
import com.realproject.aicoach.knowledge.ingestion.KnowledgeDocumentIngestionPipeline;
import com.realproject.aicoach.knowledge.mapper.KnowledgeDocumentMapper;
import com.realproject.aicoach.knowledge.mapper.KnowledgeDocumentChunkMapper;
import com.realproject.aicoach.knowledge.parser.impl.TextDocumentParser;
import org.springframework.ai.embedding.EmbeddingModel;
import com.realproject.aicoach.ai.embedding.EmbeddingService;
import com.realproject.aicoach.ai.embedding.impl.SpringAiEmbeddingService;
import com.realproject.aicoach.knowledge.storage.FileStorageService;
import com.realproject.aicoach.knowledge.exception.KnowledgeErrorCode;
import com.realproject.aicoach.knowledge.exception.KnowledgeException;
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

class KnowledgeDocumentIngestionPipelineTest {

    @TempDir
    Path tempDir;

    @Test
    void uploadsParsesAndCreatesDocumentMetadata() throws Exception {
        RecordingMapper mapper = new RecordingMapper();
        RecordingStorage storage = new RecordingStorage(tempDir);
        KnowledgeDocumentIngestionPipeline pipeline = pipeline(mapper, storage);
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "spring-ai.md",
                "text/markdown",
                "Spring AI notes".getBytes(StandardCharsets.UTF_8));

        KnowledgeDocument result = pipeline.ingest(7L, file);

        assertEquals("spring-ai", result.getTitle());
        assertEquals("MARKDOWN", result.getSourceType());
        assertEquals("spring-ai.md", result.getFileName());
        assertEquals("READY", result.getStatus());
        assertEquals(7L, result.getUserId());
        assertNotNull(result.getStoragePath());
        assertEquals(64, result.getContentHash().length());
        assertTrue(Files.exists(storage.load(result.getStoragePath())));
    }

    @Test
    void rejectsUnsupportedFileBeforeSaving() {
        RecordingStorage storage = new RecordingStorage(tempDir);
        KnowledgeDocumentIngestionPipeline pipeline = pipeline(new RecordingMapper(), storage);
        MockMultipartFile file = new MockMultipartFile(
                "file", "image.png", "image/png", new byte[]{1});

        KnowledgeException exception = assertThrows(KnowledgeException.class,
                () -> pipeline.ingest(7L, file));
        assertEquals(KnowledgeErrorCode.UNSUPPORTED_DOCUMENT_TYPE, exception.getCode());
        assertFalse(storage.saveCalled);
    }

    @Test
    void deletesSavedFileWhenNoTextCanBeExtracted() {
        RecordingStorage storage = new RecordingStorage(tempDir);
        KnowledgeDocumentIngestionPipeline pipeline = pipeline(new RecordingMapper(), storage);
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.txt", "text/plain", new byte[0]);

        KnowledgeException exception = assertThrows(KnowledgeException.class,
                () -> pipeline.ingest(7L, file));
        assertEquals(KnowledgeErrorCode.EMPTY_UPLOAD_FILE, exception.getCode());
        assertFalse(storage.saveCalled);
    }

    @Test
    void deletesSavedFileWhenParserReturnsBlankText() {
        RecordingStorage storage = new RecordingStorage(tempDir);
        KnowledgeDocumentIngestionPipeline pipeline = pipeline(new RecordingMapper(), storage);
        MockMultipartFile file = new MockMultipartFile(
                "file", "blank.txt", "text/plain", "   ".getBytes(StandardCharsets.UTF_8));

        KnowledgeException exception = assertThrows(KnowledgeException.class,
                () -> pipeline.ingest(7L, file));
        assertEquals(KnowledgeErrorCode.EMPTY_DOCUMENT_CONTENT, exception.getCode());
        assertTrue(storage.deleteCalled);
        assertFalse(Files.exists(storage.savedPath));
    }

    private static class RecordingMapper implements KnowledgeDocumentMapper {

        @Override
        public List<KnowledgeDocument> findAll(Long userId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public KnowledgeDocument findByIdAndUserId(Long id, Long userId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int update(KnowledgeDocument knowledgeDocument) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int deleteByIdAndUserId(Long id, Long userId) {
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
        return new SpringAiEmbeddingService(model);
    }

    private static KnowledgeDocumentIngestionPipeline pipeline(
            KnowledgeDocumentMapper mapper, FileStorageService storage) {
        KnowledgeDocumentChunkIndexer indexer = new KnowledgeDocumentChunkIndexer(
                new RecordingChunkMapper(), new TextChunker(500, 50), testEmbeddingService());
        return new KnowledgeDocumentIngestionPipeline(
                mapper, storage, List.of(new TextDocumentParser()), indexer);
    }

    private static class RecordingChunkMapper implements KnowledgeDocumentChunkMapper {
        @Override
        public int insertBatch(List<KnowledgeDocumentChunk> chunks) {
            return chunks.size();
        }

        @Override
        public List<KnowledgeDocumentChunk> findByDocumentIdAndUserId(
                Long documentId, Long userId) {
            return List.of();
        }

        @Override
        public List<com.realproject.aicoach.rag.dto.KnowledgeSearchResult> searchSimilar(
                String embedding, Long userId, int topK, double minScore) {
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

