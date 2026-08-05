package com.realproject.aicoach.rag.controller;

import com.realproject.aicoach.rag.dto.KnowledgeSearchRequest;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;
import com.realproject.aicoach.rag.retriever.KnowledgeRetriever;
import com.realproject.aicoach.auth.security.AuthenticatedUser;
import com.realproject.aicoach.common.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/api/knowledge/search")
@Tag(name = "RAG 问答", description = "用户私有知识库的向量检索与增强问答")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class KnowledgeSearchController {

    private final KnowledgeRetriever knowledgeRetriever;

    public KnowledgeSearchController(KnowledgeRetriever knowledgeRetriever) {
        this.knowledgeRetriever = knowledgeRetriever;
    }

    /**
     * 搜索知识文档返回相似知识文档列表
     * @param request 搜索请求
     * @return 相似知识文档列表
     */
    @PostMapping
    @Operation(summary = "向量检索知识文本块", description = "在当前用户知识库内按相似度阈值和 TopK 查询")
    public List<KnowledgeSearchResult> search(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody KnowledgeSearchRequest request) {
        log.info("问题: {}", request.query());
        List<KnowledgeSearchResult> results = knowledgeRetriever.search(user.id(), request);
        log.info("返回文本块数量: {}", results.size());
        return results;
    }
}
