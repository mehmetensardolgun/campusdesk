package com.campusdesk.web;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads and writes flat JSON objects (text, numbers, true, false, null). */
final class Json {
    private static final String TEXT = "\"((?:[^\"\\\\\\x00-\\x1f]|\\\\[\"\\\\/bfnrt]|\\\\u[0-9a-fA-F]{4})*+)\"";
    private static final Pattern FIELD =
            Pattern.compile("\\s*" + TEXT + "\\s*:\\s*(?:" + TEXT + "|(-?\\d+(?:\\.\\d+)?|true|false|null))\\s*");
    private static final Pattern ESCAPE = Pattern.compile("\\\\(?:u([0-9a-fA-F]{4})|(.))");

    private Json() {}

    /** Returns every value as text, null stays null. Anything but a flat object gives an IllegalArgumentException. */
    static Map<String, String> read(String text) {
        String object = text.strip();
        if (object.length() < 2 || !object.startsWith("{") || !object.endsWith("}")) {
            throw new IllegalArgumentException("not a JSON object");
        }
        String content = object.substring(1, object.length() - 1);
        Map<String, String> fields = new LinkedHashMap<>();
        if (content.isBlank()) {
            return fields;
        }
        Matcher field = FIELD.matcher(content);
        int position = 0;
        while (true) {
            if (!field.find(position) || field.start() != position) {
                throw new IllegalArgumentException("unreadable JSON field");
            }
            String literal = field.group(3);
            fields.put(unescape(field.group(1)),
                    literal == null ? unescape(field.group(2)) : literal.equals("null") ? null : literal);
            position = field.end();
            if (position == content.length()) {
                return fields;
            }
            if (content.charAt(position++) != ',') {
                throw new IllegalArgumentException("unreadable JSON object");
            }
        }
    }

    static String write(Map<String, Object> fields) {
        StringBuilder json = new StringBuilder("{");
        fields.forEach((name, value) -> {
            if (json.length() > 1) {
                json.append(',');
            }
            json.append(quote(name)).append(':');
            boolean plain = value == null || value instanceof Number || value instanceof Boolean;
            json.append(plain ? String.valueOf(value) : quote(value.toString()));
        });
        return json.append('}').toString();
    }

    private static String unescape(String text) {
        return ESCAPE.matcher(text).replaceAll(m -> Matcher.quoteReplacement(m.group(1) != null
                ? String.valueOf((char) Integer.parseInt(m.group(1), 16))
                : switch (m.group(2)) {
                    case "b" -> "\b";
                    case "f" -> "\f";
                    case "n" -> "\n";
                    case "r" -> "\r";
                    case "t" -> "\t";
                    default -> m.group(2);
                }));
    }

    private static String quote(String text) {
        StringBuilder quoted = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"' -> quoted.append("\\\"");
                case '\\' -> quoted.append("\\\\");
                case '\n' -> quoted.append("\\n");
                case '\r' -> quoted.append("\\r");
                case '\t' -> quoted.append("\\t");
                default -> quoted.append(c < 0x20 ? String.format("\\u%04x", (int) c) : String.valueOf(c));
            }
        }
        return quoted.append('"').toString();
    }
}
