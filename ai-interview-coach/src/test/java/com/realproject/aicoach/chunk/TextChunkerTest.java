package com.realproject.aicoach.chunk;

import com.realproject.aicoach.knowledge.chunk.TextChunker;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextChunkerTest {

    @Test
    void splitsTextWithOverlap() {
        TextChunker chunker = new TextChunker(10, 2);

        List<String> chunks = chunker.split("0123456789abcdefghij");

        assertEquals(List.of("0123456789", "89abcdefgh", "ghij"), chunks);
        assertTrue(chunks.get(0).endsWith("89"));
        assertTrue(chunks.get(1).startsWith("89"));
    }

    @Test
    void blankTextProducesNoChunks() {
        assertTrue(new TextChunker().split(" \n ").isEmpty());
    }
}
