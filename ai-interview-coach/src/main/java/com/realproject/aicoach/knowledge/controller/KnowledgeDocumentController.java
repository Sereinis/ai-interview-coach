package com.realproject.aicoach.knowledge.controller;

import com.realproject.aicoach.knowledge.dto.CreateKnowledgeDocumentRequest;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocument;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocumentChunk;
import com.realproject.aicoach.knowledge.dto.UpdateKnowledgeDocumentRequest;
import com.realproject.aicoach.knowledge.service.KnowledgeDocumentService;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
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
    public KnowledgeDocument upload(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestPart("file") MultipartFile file) {
        log.info("上传知识文档: {}", file);
        return service.upload(user.id(), file);
    }

    /*
    * 通过id查找知识分块*/
    @GetMapping("/{id}/chunks")
    public List<KnowledgeDocumentChunk> findChunks(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id) {
        log.info("查找id: {}", id);
        return service.findChunks(user.id(), id);
    }


}
