package com.realproject.aicoach.service;

import com.realproject.aicoach.auth.entity.UserAccount;
import com.realproject.aicoach.auth.mapper.UserAccountMapper;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocument;
import com.realproject.aicoach.knowledge.entity.KnowledgeDocumentChunk;
import com.realproject.aicoach.knowledge.mapper.KnowledgeDocumentChunkMapper;
import com.realproject.aicoach.knowledge.mapper.KnowledgeDocumentMapper;
import com.realproject.aicoach.rag.dto.KnowledgeSearchResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
@DirtiesContext
class PgVectorUserIsolationIntegrationTest {

    @Autowired
    private UserAccountMapper userMapper;

    @Autowired
    private KnowledgeDocumentMapper documentMapper;

    @Autowired
    private KnowledgeDocumentChunkMapper chunkMapper;

    @Test
    void filtersByUserBeforeVectorRanking() {
        String suffix = Long.toString(Math.abs(System.nanoTime() % 1_000_000_000L));
        UserAccount userA = createUser("va_" + suffix);
        UserAccount userB = createUser("vb_" + suffix);
        KnowledgeDocument documentA = createDocument(userA.getId(), "A 的向量文档");
        KnowledgeDocument documentB = createDocument(userB.getId(), "B 的向量文档");

        String sameEmbedding = unitVector();
        chunkMapper.insertBatch(List.of(
                chunk(documentA.getId(), "仅属于用户 A 的内容", sameEmbedding),
                chunk(documentB.getId(), "仅属于用户 B 的内容", sameEmbedding)));

        List<KnowledgeSearchResult> resultsA =
                chunkMapper.searchSimilar(sameEmbedding, userA.getId(), 10, 0.99);
        List<KnowledgeSearchResult> resultsB =
                chunkMapper.searchSimilar(sameEmbedding, userB.getId(), 10, 0.99);

        assertEquals(1, resultsA.size());
        assertEquals(documentA.getId(), resultsA.getFirst().documentId());
        assertEquals("仅属于用户 A 的内容", resultsA.getFirst().content());
        assertEquals(1, resultsB.size());
        assertEquals(documentB.getId(), resultsB.getFirst().documentId());
        assertEquals("仅属于用户 B 的内容", resultsB.getFirst().content());
    }

    private UserAccount createUser(String username) {
        return userMapper.insertAndReturn(UserAccount.builder()
                .username(username)
                .email(username + "@example.com")
                .passwordHash("not-used-in-this-test")
                .build());
    }

    private KnowledgeDocument createDocument(Long userId, String title) {
        return documentMapper.insertAndReturn(KnowledgeDocument.builder()
                .userId(userId)
                .title(title)
                .sourceType("TEXT")
                .status("READY")
                .build());
    }

    private KnowledgeDocumentChunk chunk(Long documentId, String content, String embedding) {
        return KnowledgeDocumentChunk.builder()
                .documentId(documentId)
                .chunkIndex(0)
                .content(content)
                .tokenCount(10)
                .embedding(embedding)
                .build();
    }

    private String unitVector() {
        StringBuilder vector = new StringBuilder("[1");
        for (int i = 1; i < 1024; i++) {
            vector.append(",0");
        }
        return vector.append(']').toString();
    }
}
