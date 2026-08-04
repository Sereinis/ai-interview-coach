package com.realproject.aicoach.rag.controller;

import com.realproject.aicoach.rag.dto.KnowledgeSearchRequest;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;
import com.realproject.aicoach.rag.retriever.KnowledgeRetriever;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/api/knowledge/search")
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
    public List<KnowledgeSearchResult> search(@Valid @RequestBody KnowledgeSearchRequest request) {
        log.info("问题: {}", request.query());
        List<KnowledgeSearchResult> results = knowledgeRetriever.search(request);
        log.info("返回文本块数量: {}", results.size());
        return results;
    }
}
