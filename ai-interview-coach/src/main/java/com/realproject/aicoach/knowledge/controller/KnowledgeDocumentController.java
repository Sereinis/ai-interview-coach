package com.realproject.aicoach.knowledge.controller;

import com.realproject.aicoach.knowledge.dto.CreateKnowledgeDocumentRequest;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocument;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocumentChunk;
import com.realproject.aicoach.knowledge.dto.UpdateKnowledgeDocumentRequest;
import com.realproject.aicoach.knowledge.service.KnowledgeDocumentService;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import com.realproject.aicoach.common.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge/documents")
@Slf4j
@Tag(name = "知识文档", description = "当前用户知识文档的创建、上传、查询、修改和删除")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class KnowledgeDocumentController {

    private final KnowledgeDocumentService service;

    public KnowledgeDocumentController(KnowledgeDocumentService service) {
        this.service = service;
    }

    /**
     * 获取所有知识文档
     * @return 所有知识文档列表
     */
    @GetMapping
    @Operation(summary = "查询当前用户全部文档")
    public List<KnowledgeDocument> findAll(
            @AuthenticationPrincipal AuthenticatedUser user) {
        return service.findAll(user.id());
    }
    /*
    * 按id获取知识文档
    * @param id 知识文档id
    * @return 知识文档
    */
    @GetMapping("/{id}")
    @Operation(summary = "查询文档详情")
    public KnowledgeDocument findById(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id) {
        return service.findById(user.id(), id);
    }
    /**
    * 更新知识文档
    * @param id 知识文档id
    * @param request 更新后的知识文档请求
    * @return 更新后的知识文档
    */
    @PutMapping("/{id}")
    @Operation(summary = "修改文档元数据")
    public KnowledgeDocument update(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @RequestBody UpdateKnowledgeDocumentRequest request) {
        KnowledgeDocument knowledgeDocument = service.update(user.id(), id, request);
        log.info("update knowledge document: {}", knowledgeDocument);
        return knowledgeDocument;
    }
    /**
    * 删除知识文档
    * @param id 知识文档id
    */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除文档")
    public void delete(@AuthenticationPrincipal AuthenticatedUser user,
                       @PathVariable Long id) {
        service.delete(user.id(), id);
    }
    /**
    * 创建知识文档
    * @param document 创建的知识文档
    * @return 创建的知识文档
    */
    @PostMapping
    @Operation(summary = "创建文档元数据")
    public KnowledgeDocument create(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CreateKnowledgeDocumentRequest document) {
        return service.create(user.id(), document);
    }

    /*
    * 上传知识文档文件
    * @param file
    * @return 上传的知识文档
    */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传并自动入库文档", description = "保存文件、解析、分块、生成向量并写入 PGVector")
    public KnowledgeDocument upload(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestPart("file") MultipartFile file) {
        log.info("上传知识文档: {}", file);
        return service.upload(user.id(), file);
    }

    /*
    * 通过id查找知识分块*/
    @GetMapping("/{id}/chunks")
    @Operation(summary = "查询文档文本块")
    public List<KnowledgeDocumentChunk> findChunks(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id) {
        log.info("查找id: {}", id);
        return service.findChunks(user.id(), id);
    }


}
