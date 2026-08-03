package com.realproject.aicoach.service.Impl;

import com.realproject.aicoach.dto.CreateKnowledgeDocumentRequest;
import com.realproject.aicoach.entity.KnowledgeDocument;
import com.realproject.aicoach.dto.UpdateKnowledgeDocumentRequest;
import com.realproject.aicoach.chunk.TextChunker;
import com.realproject.aicoach.entity.KnowledgeDocumentChunk;
import com.realproject.aicoach.mapper.KnowledgeDocumentMapper;
import com.realproject.aicoach.mapper.KnowledgeDocumentChunkMapper;
import com.realproject.aicoach.parser.DocumentParser;
import com.realproject.aicoach.service.EmbeddingService;
import com.realproject.aicoach.storage.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class KnowledgeDocumentService {

    private final KnowledgeDocumentMapper mapper;
    private final FileStorageService fileStorageService;
    private final List<DocumentParser> documentParsers;
    private final KnowledgeDocumentChunkMapper chunkMapper;
    private final TextChunker textChunker;
    private final EmbeddingService embeddingService;

    public KnowledgeDocumentService(KnowledgeDocumentMapper mapper,
                                    FileStorageService fileStorageService,
                                    List<DocumentParser> documentParsers,
                                    KnowledgeDocumentChunkMapper chunkMapper,
                                    TextChunker textChunker,
                                    EmbeddingService embeddingService) {
        this.mapper = mapper;
        this.fileStorageService = fileStorageService;
        this.documentParsers = documentParsers;
        this.chunkMapper = chunkMapper;
        this.textChunker = textChunker;
        this.embeddingService = embeddingService;
    }

    public List<KnowledgeDocument> findAll() {
        return mapper.findAll();
    }

    /**
    * 根据id查询知识文档
    * @param id 知识文档id
    * @return 知识文档
    */
    public KnowledgeDocument findById(Long id) {
        return mapper.findById(id);
    }

    /**
    * 更新知识文档
    * @param id 知识文档id
    * @param request 更新后的知识文档请求
    * @return 更新后的知识文档
    */
    public KnowledgeDocument update(Long id, UpdateKnowledgeDocumentRequest request) {
        KnowledgeDocument knowledgeDocument = new KnowledgeDocument();
        BeanUtils.copyProperties(request, knowledgeDocument);
        knowledgeDocument.setId(id);
        int affected = mapper.update(knowledgeDocument);
        if (affected == 0) {
            throw new IllegalArgumentException("document not found: " + id);
        }
        return mapper.findById(id);
    }

    /**
    * 删除知识文档
    * @param id 知识文档id
    */
    public void delete(Long id) {
        mapper.deleteById(id);
    }

    /**
    * 创建知识文档
    * @param document 创建的知识文档请求
    * @return 创建的知识文档
    */
    public KnowledgeDocument create(@Valid CreateKnowledgeDocumentRequest document) {
        KnowledgeDocument knowledgeDocument = new KnowledgeDocument();
        BeanUtils.copyProperties(document, knowledgeDocument);
        return mapper.insertAndReturn(knowledgeDocument);
    }

    /**
    * 上传知识文档
    * @param file 上传的知识文件
    * @return 上传的知识文档
    */
    @Transactional
    public KnowledgeDocument upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("uploaded file must not be empty");
        }

        String originalFilename = StringUtils.cleanPath(
                Objects.requireNonNullElse(file.getOriginalFilename(), ""));
        String extension = StringUtils.getFilenameExtension(originalFilename);
        if (!StringUtils.hasText(originalFilename)
                || originalFilename.contains("..")
                || !StringUtils.hasText(extension)) {
            throw new IllegalArgumentException("uploaded file must have a valid filename and extension");
        }

        String normalizedExtension = extension.toLowerCase(Locale.ROOT);
        DocumentParser parser = documentParsers.stream()
                .filter(item -> item.supports(normalizedExtension))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "unsupported document type: " + normalizedExtension));

        String storagePath = null;
        try {
            storagePath = fileStorageService.save(file);
            Path savedFile = fileStorageService.load(storagePath);
            String content = parser.parse(savedFile);
            if (!StringUtils.hasText(content)) {
                throw new IllegalArgumentException("no text could be extracted from the document");
            }

            KnowledgeDocument document = KnowledgeDocument.builder()
                    .title(buildTitle(originalFilename, extension))
                    .sourceType(toSourceType(normalizedExtension))
                    .fileName(originalFilename)
                    .storagePath(storagePath)
                    .contentHash(sha256(content))
                    .status("READY")
                    .build();
            KnowledgeDocument savedDocument = mapper.insertAndReturn(document);
            saveChunks(savedDocument.getId(), content);
            return savedDocument;
        } catch (IOException exception) {
            deleteQuietly(storagePath);
            throw new IllegalStateException("failed to save or parse uploaded document", exception);
        } catch (RuntimeException exception) {
            deleteQuietly(storagePath);
            throw exception;
        }
    }

    /**
    * 根据知识文档id查询文本块
    * @param documentId 知识文档id
    * @return 文本块列表
    */
    public List<KnowledgeDocumentChunk> findChunks(Long documentId) {
        return chunkMapper.findByDocumentId(documentId);
    }

    /**
    * 保存知识文档的文本块
    * @param documentId 知识文档id
    * @param content 文本内容
    */
    private void saveChunks(Long documentId, String content) {
        List<String> chunks = textChunker.split(content);
        if (chunks.isEmpty()) {
            throw new IllegalArgumentException("no text chunks were generated");
        }
        List<KnowledgeDocumentChunk> entities = new ArrayList<>(chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            entities.add(KnowledgeDocumentChunk.builder()
                    .documentId(documentId)
                    .chunkIndex(i)
                    .content(chunk)
                    .tokenCount(textChunker.estimateTokenCount(chunk))
                    .embedding(embeddingService.embedAsPgVector(chunk))
                    .build());
        }
        chunkMapper.insertBatch(entities);
    }

    /**
    * 构建知识文档标题
    * @param filename 文件名
    * @param extension 文件名扩展名
    * @return 知识文档标题
    */
    private String buildTitle(String filename, String extension) {
        String suffix = "." + extension;
        return filename.substring(0, filename.length() - suffix.length());
    }

    private String toSourceType(String extension) {
        return switch (extension) {
            case "md" -> "MARKDOWN";
            case "txt" -> "TEXT";
            case "pdf" -> "PDF";
            default -> throw new IllegalArgumentException(
                    "unsupported document type: " + extension);
        };
    }

    /**
    * 计算内容的SHA-256哈希值
    * @param content 要哈希的内容
    * @return 内容的SHA-256哈希值
    */
    private String sha256(String content) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    /**
    * 安静删除文件
    * @param storagePath 存储路径
    */
    private void deleteQuietly(String storagePath) {
        if (storagePath == null) {
            return;
        }
        try {
            fileStorageService.delete(storagePath);
        } catch (IOException ignored) {
            // Preserve the original upload failure.
        }
    }
}
