package com.campusdesk.web;

/** Answer to an HTTP request: status code and JSON body. */
record Response(int status, String json) {

    static Response error(int status, String code) {
        return new Response(status, "{\"error\":\"" + code + "\"}");
    }
}
