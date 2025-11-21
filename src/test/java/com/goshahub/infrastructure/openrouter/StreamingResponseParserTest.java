package com.goshahub.infrastructure.openrouter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for StreamingResponseParser.
 * 
 * Tests SSE parsing, content extraction, and error handling.
 */
class StreamingResponseParserTest {

    private StreamingResponseParser parser;

    @BeforeEach
    void setUp() {
        parser = new StreamingResponseParser();
    }

    @Test
    void testParseChunk_withStandardFormat() {
        // Z.AI / Novita / Grok format
        String chunk = "{\"id\":\"gen-123\",\"choices\":[{\"delta\":{\"content\":\"Hello\",\"reasoning\":\"test\"}}]}";
        
        String result = parser.parseChunk(chunk);
        
        assertEquals("Hello", result);
    }

    @Test
    void testParseChunk_withDataPrefix() {
        String chunk = "data: {\"choices\":[{\"delta\":{\"content\":\"World\"}}]}";
        
        String result = parser.parseChunk(chunk);
        
        assertEquals("World", result);
    }

    @Test
    void testParseChunk_multipleJsonObjects() {
        String chunk = "{\"choices\":[{\"delta\":{\"content\":\"Hello\"}}]}\n{\"choices\":[{\"delta\":{\"content\":\" World\"}}]}";
        
        String result = parser.parseChunk(chunk);
        
        assertEquals("Hello World", result);
    }

    @Test
    void testParseChunk_ignoresReasoningFields() {
        String chunk = "{\"choices\":[{\"delta\":{\"content\":\"Test\",\"reasoning\":\"Should be ignored\",\"reasoning_details\":[]}}]}";
        
        String result = parser.parseChunk(chunk);
        
        assertEquals("Test", result);
        assertFalse(result.contains("Should be ignored"));
    }

    @Test
    void testParseChunk_emptyContent() {
        String chunk = "{\"choices\":[{\"delta\":{\"content\":\"\"}}]}";
        
        String result = parser.parseChunk(chunk);
        
        assertEquals("", result);
    }

    @Test
    void testParseChunk_noContent() {
        String chunk = "{\"choices\":[{\"delta\":{\"reasoning\":\"only reasoning\"}}]}";
        
        String result = parser.parseChunk(chunk);
        
        assertEquals("", result);
    }

    @Test
    void testParseChunk_malformedJson() {
        String chunk = "{invalid json}";
        
        String result = parser.parseChunk(chunk);
        
        assertEquals("", result); // Should not throw, just return empty
    }

    @Test
    void testParseChunk_nullInput() {
        String result = parser.parseChunk(null);
        
        assertEquals("", result);
    }

    @Test
    void testParseChunk_emptyInput() {
        String result = parser.parseChunk("");
        
        assertEquals("", result);
    }

    @Test
    void testIsDoneMarker_withDoneString() {
        String chunk = "data: [DONE]";
        
        boolean result = parser.isDoneMarker(chunk);
        
        assertTrue(result);
    }

    @Test
    void testIsDoneMarker_withFinishReason() {
        String chunk = "{\"choices\":[{\"delta\":{},\"finish_reason\":\"stop\"}]}";
        
        boolean result = parser.isDoneMarker(chunk);
        
        assertTrue(result);
    }

    @Test
    void testIsDoneMarker_withContent() {
        String chunk = "{\"choices\":[{\"delta\":{\"content\":\"Hello\"}}]}";
        
        boolean result = parser.isDoneMarker(chunk);
        
        assertFalse(result);
    }

    @Test
    void testIsDoneMarker_nullInput() {
        boolean result = parser.isDoneMarker(null);
        
        assertFalse(result);
    }

    @Test
    void testParseChunk_realZAIFormat() {
        // Real format from debug.md
        String chunk = "data: {\"id\":\"gen-1763720148\",\"provider\":\"Z.AI\",\"model\":\"z-ai/glm-4.5-air:free\"," +
                "\"choices\":[{\"index\":0,\"delta\":{\"role\":\"assistant\",\"content\":\"Привет\"," +
                "\"reasoning\":\"О\",\"reasoning_details\":[{\"type\":\"reasoning.text\"}]}," +
                "\"finish_reason\":null}]}";
        
        String result = parser.parseChunk(chunk);
        
        assertEquals("Привет", result);
        assertFalse(result.contains("reasoning"));
    }

    @Test
    void testParseChunk_realNovitatFormat() {
        // Real format from debug.md
        String chunk = "{\"id\":\"gen-1763720398\",\"provider\":\"Novita\",\"model\":\"kwaipilot/kat-coder-pro:free\"," +
                "\"choices\":[{\"index\":0,\"delta\":{\"role\":\"assistant\",\"content\":\"Пр\"}," +
                "\"finish_reason\":null}]}";
        
        String result = parser.parseChunk(chunk);
        
        assertEquals("Пр", result);
    }
}
