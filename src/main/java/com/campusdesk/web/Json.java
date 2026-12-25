package com.campusdesk.web;

import java.util.Map;

/** Reads and writes flat JSON objects (text, numbers, true, false, null). */
final class Json {
    private Json() {}

    static Map<String, String> read(String text) {
        return Map.of(); // RED stub (C17)
    }

    static String write(Map<String, Object> fields) {
        return ""; // RED stub (C17)
    }
}
