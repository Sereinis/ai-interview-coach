package com.realproject.aicoach.knowledge.ingestion;

import com.realproject.aicoach.knowledge.entity.KnowledgeDocument;
import com.realproject.aicoach.knowledge.exception.KnowledgeErrorCode;
import com.realproject.aicoach.knowledge.exception.KnowledgeException;
import com.realproject.aicoach.knowledge.mapper.KnowledgeDocumentMapper;
import com.realproject.aicoach.knowledge.parser.DocumentParser;
import com.realproject.aicoach.knowledge.storage.FileStorageService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** 编排上传、解析、文档落库和知识片段索引流程。 */
@Component
public class KnowledgeDocumentIngestionPipeline {

    private final KnowledgeDocumentMapper documentMapper;
    private final FileStorageService fileStorageService;
    private final List<DocumentParser> documentParsers;
    private final KnowledgeDocumentChunkIndexer chunkIndexer;

    public KnowledgeDocumentIngestionPipeline(KnowledgeDocumentMapper documentMapper,
                                              FileStorageService fileStorageService,
                                              List<DocumentParser> documentParsers,
                                              KnowledgeDocumentChunkIndexer chunkIndexer) {
        this.documentMapper = documentMapper;
        this.fileStorageService = fileStorageService;
        this.documentParsers = documentParsers;
        this.chunkIndexer = chunkIndexer;
    }

    public KnowledgeDocument ingest(Long userId, MultipartFile file) {
    // 检查文件是否为空抛出异常
        if (file == null || file.isEmpty()) {
            throw new KnowledgeException(KnowledgeErrorCode.EMPTY_UPLOAD_FILE,
                    HttpStatus.BAD_REQUEST, "Uploaded file must not be empty");
        }
    // 检查文件名是否有效抛出异常
        String originalFilename = StringUtils.cleanPath(
                Objects.requireNonNullElse(file.getOriginalFilename(), ""));
        String extension = StringUtils.getFilenameExtension(originalFilename);
        if (!StringUtils.hasText(originalFilename)
                || originalFilename.contains("..")
                || !StringUtils.hasText(extension)) {
            throw new KnowledgeException(KnowledgeErrorCode.INVALID_FILE_NAME,
                    HttpStatus.BAD_REQUEST,
                    "Uploaded file must have a valid filename and extension");
        }

        // 匹配文档解析器
        String normalizedExtension = extension.toLowerCase(Locale.ROOT);
        DocumentParser parser = documentParsers.stream()
                .filter(item -> item.supports(normalizedExtension))
                .findFirst()
                .orElseThrow(() -> new KnowledgeException(
                        KnowledgeErrorCode.UNSUPPORTED_DOCUMENT_TYPE,
                        HttpStatus.BAD_REQUEST,
                        "Unsupported document type: " + normalizedExtension));

        String storagePath = null;
        try {
            // 保存文件到存储服务
            storagePath = fileStorageService.save(file);
            // 获取文件绝对路径
            Path savedFile = fileStorageService.load(storagePath);
            // 解析文档内容 无内容抛出异常
            String content = parser.parse(savedFile);
            if (!StringUtils.hasText(content)) {
                throw new KnowledgeException(KnowledgeErrorCode.EMPTY_DOCUMENT_CONTENT,
                        HttpStatus.BAD_REQUEST,
                        "No text could be extracted from the document");
            }
            // 构建文档实体
            KnowledgeDocument document = KnowledgeDocument.builder()
                    .userId(userId)
                    .title(buildTitle(originalFilename, extension))
                    .sourceType(toSourceType(normalizedExtension))
                    .fileName(originalFilename)
                    .storagePath(storagePath)
                    .contentHash(sha256(content))
                    .status("READY")
                    .build();
            KnowledgeDocument savedDocument = documentMapper.insertAndReturn(document);
            //文档分块并向量化入库
            chunkIndexer.index(savedDocument.getId(), content);
            return savedDocument;
        } catch (IOException exception) {
            deleteQuietly(storagePath);
            KnowledgeErrorCode code = storagePath == null
                    ? KnowledgeErrorCode.DOCUMENT_STORAGE_FAILED
                    : KnowledgeErrorCode.DOCUMENT_PARSE_FAILED;
            String message = storagePath == null
                    ? "Failed to store uploaded document"
                    : "Failed to parse uploaded document";
            throw new KnowledgeException(code, HttpStatus.INTERNAL_SERVER_ERROR,
                    message, exception);
        } catch (RuntimeException exception) {
            deleteQuietly(storagePath);
            throw exception;
        }
    }

    /** 构建文档标题 */
       private String buildTitle(String filename, String extension) {
        String suffix = "." + extension;
        return filename.substring(0, filename.length() - suffix.length());
    }
    /** 转换为文档来源类型 */
       private String toSourceType(String extension) {
        return switch (extension) {
            case "md" -> "MARKDOWN";
            case "txt" -> "TEXT";
            case "pdf" -> "PDF";
            default -> throw new KnowledgeException(
                    KnowledgeErrorCode.UNSUPPORTED_DOCUMENT_TYPE,
                    HttpStatus.BAD_REQUEST,
                    "Unsupported document type: " + extension);
        };
    }
    /** 计算文档内容的SHA-256哈希值 */
       private String sha256(String content) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
    /** 安静删除文件 */
       private void deleteQuietly(String storagePath) {
        if (storagePath == null) {
            return;
        }
        try {
            fileStorageService.delete(storagePath);
        } catch (IOException ignored) {
            // Preserve the original ingestion failure.
        }
    }
}
