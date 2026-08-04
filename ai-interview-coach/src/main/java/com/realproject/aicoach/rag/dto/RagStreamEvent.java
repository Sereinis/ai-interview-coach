package com.realproject.aicoach.rag.dto;

/** SSE 事件：type 用于区分来源、答案片段、结束和错误。 */
public record RagStreamEvent(String type, Object data) {
    public static RagStreamEvent sources(Object data) { return new RagStreamEvent("sources", data); }
    public static RagStreamEvent content(String data) { return new RagStreamEvent("content", data); }
    public static RagStreamEvent done() { return new RagStreamEvent("done", null); }
    public static RagStreamEvent error(String data) { return new RagStreamEvent("error", data); }
}
