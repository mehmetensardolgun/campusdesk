package com.campusdesk.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

/** HTTP entry point of CampusDesk. Logs method, path and status only, never query or body (SR-18). */
public final class WebServer {
    private static final Logger LOGGER = Logger.getLogger(WebServer.class.getName());

    /** A longer body is cut off here and is then rejected as unreadable JSON. */
    private static final int MAX_BODY_BYTES = 64 * 1024;

    private final HttpServer server;
    private final ExecutorService workers = Executors.newFixedThreadPool(8);
    private final String version;
    private final TicketApi api;

    private WebServer(HttpServer server, String version, TicketApi api) {
        this.server = server;
        this.version = version;
        this.api = api;
    }

    public static WebServer start(InetSocketAddress address, String version, TicketApi api) throws IOException {
        WebServer web = new WebServer(HttpServer.create(address, 0), version, api);
        web.server.createContext("/", web::handle);
        web.server.setExecutor(web.workers);
        web.server.start();
        return web;
    }

    public int port() {
        return server.getAddress().getPort();
    }

    public void stop() {
        server.stop(0);
        workers.shutdown();
    }

    private void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        Response response;
        try {
            response = answer(exchange);
        } catch (RuntimeException e) {
            // Only the type is logged: the message of an exception may contain ticket content.
            LOGGER.severe("unexpected " + e.getClass().getName());
            response = Response.error(500, "INTERNAL_ERROR");
        }
        LOGGER.info(method + " " + exchange.getRequestURI().getRawPath() + " " + response.status());
        send(exchange, response);
    }

    private Response answer(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/tickets") || path.startsWith("/tickets/") || path.equals("/dashboard")) {
            String userId = exchange.getRequestHeaders().getFirst("X-User-Id");
            String body = new String(exchange.getRequestBody().readNBytes(MAX_BODY_BYTES), StandardCharsets.UTF_8);
            return api.answer(method, path, userId, body);
        }
        if (!path.equals("/") && !path.equals("/health")) {
            return Response.error(404, "NOT_FOUND");
        }
        if (!method.equals("GET")) {
            return Response.error(405, "METHOD_NOT_ALLOWED");
        }
        if (path.equals("/")) {
            return new Response(200, "text/html; charset=utf-8", page());
        }
        return new Response(200, "{\"status\":\"UP\",\"version\":\"" + version + "\"}");
    }

    private static String page() throws IOException {
        try (InputStream file = WebServer.class.getResourceAsStream("/index.html")) {
            return new String(file.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void send(HttpExchange exchange, Response response) throws IOException {
        byte[] bytes = response.body().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", response.contentType());
        exchange.sendResponseHeaders(response.status(), bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
