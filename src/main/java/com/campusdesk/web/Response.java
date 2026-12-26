package com.campusdesk.web;

/** Answer to an HTTP request: status code, content type and body. */
record Response(int status, String contentType, String body) {

    /** An answer in JSON. */
    Response(int status, String json) {
        this(status, "application/json", json);
    }

    static Response error(int status, String code) {
        return new Response(status, "{\"error\":\"" + code + "\"}");
    }
}
