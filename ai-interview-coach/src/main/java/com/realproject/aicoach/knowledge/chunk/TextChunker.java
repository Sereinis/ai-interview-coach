package com.realproject.aicoach.knowledge.chunk;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 将解析后的文本切成可独立检索的片段。
 * 当前使用字符数估算，后续接入具体模型后再替换为真实 token 计算。
 */
@Component
public class TextChunker {

    private static final int DEFAULT_CHUNK_SIZE = 500;
    private static final int DEFAULT_OVERLAP_SIZE = 50;

    private final int chunkSize;
    private final int overlapSize;

    public TextChunker() {
        this(DEFAULT_CHUNK_SIZE, DEFAULT_OVERLAP_SIZE);
    }

    public TextChunker(int chunkSize, int overlapSize) {
        if (chunkSize <= 0 || overlapSize < 0 || overlapSize >= chunkSize) {
            throw new IllegalArgumentException("chunk size must be positive and overlap must be smaller than chunk size");
        }
        this.chunkSize = chunkSize;
        this.overlapSize = overlapSize;
    }

    public List<String> split(String text) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }

        String normalized = text.replace("\r\n", "\n").replace('\r', '\n').trim();
        List<String> chunks = new ArrayList<>();
        int step = chunkSize - overlapSize;
        for (int start = 0; start < normalized.length(); start += step) {
            int end = Math.min(start + chunkSize, normalized.length());
            String chunk = normalized.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }
            if (end == normalized.length()) {
                break;
            }
        }
        return chunks;
    }

    /*
    * 临时粗略计算token消耗*/
    public int estimateTokenCount(String chunk) {
        return chunk == null ? 0 : Math.max(1, (int) Math.ceil(chunk.codePointCount(0, chunk.length()) / 2.0));
    }
}
