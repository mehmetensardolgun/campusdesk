package com.campusdesk.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class JsonTest {

    @Test
    void readsTextNumbersAndNull() {
        Map<String, String> expected = new LinkedHashMap<>();
        expected.put("note", "Printer fixed");
        expected.put("version", "3");
        expected.put("reason", null);
        assertEquals(expected, Json.read(" { \"note\" : \"Printer fixed\", \"version\": 3, \"reason\":null } "));
    }

    @Test
    void readsEscapedCharacters() {
        assertEquals(Map.of("note", "a \"quote\", a \\ and\na new line, \u011f\u015f"),
                Json.read("{\"note\":\"a \\\"quote\\\", a \\\\ and\\na new line, \\u011f\u015f\"}"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "[]", "{", "{\"a\"}", "{\"a\":}", "{\"a\":1,}", "{\"a\":1} x", "{\"a\":\"open}",
            "{\"a\":{\"b\":1}}", "{\"a\":\"\\q\"}", "{\"a\":\"\\u00\"}"})
    void anythingElseIsRejected(String text) {
        assertThrows(IllegalArgumentException.class, () -> Json.read(text));
    }

    @Test
    void writesEveryTypeAndEscapesText() {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("title", "a \"quote\" \\ \n\u0001 \u011f");
        fields.put("version", 3L);
        fields.put("overdue", true);
        fields.put("assigneeId", null);
        assertEquals("{\"title\":\"a \\\"quote\\\" \\\\ \\n\\u0001 \u011f\",\"version\":3,\"overdue\":true,\"assigneeId\":null}",
                Json.write(fields));
    }
}
