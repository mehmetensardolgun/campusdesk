package com.campusdesk.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

/** HTTP entry point of CampusDesk. Logs method, path and status only, never query or body (SR-18). */
public final class WebServer {
    private static final Logger LOGGER = Logger.getLogger(WebServer.class.getName());

    private final HttpServer server;
    private final ExecutorService workers = Executors.newFixedThreadPool(8);
    private final String version;

    private WebServer(HttpServer server, String version) {
        this.server = server;
        this.version = version;
    }

    public static WebServer start(InetSocketAddress address, String version) throws IOException {
        WebServer web = new WebServer(HttpServer.create(address, 0), version);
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
        Response response = answer(method, exchange.getRequestURI().getPath());
        LOGGER.info(method + " " + exchange.getRequestURI().getRawPath() + " " + response.status());
        send(exchange, response);
    }

    private Response answer(String method, String path) {
        if (!path.equals("/health")) {
            return new Response(404, "{\"error\":\"NOT_FOUND\"}");
        }
        if (!method.equals("GET")) {
            return new Response(405, "{\"error\":\"METHOD_NOT_ALLOWED\"}");
        }
        return new Response(200, "{\"status\":\"UP\",\"version\":\"" + version + "\"}");
    }

    private static void send(HttpExchange exchange, Response response) throws IOException {
        byte[] bytes = response.json().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(response.status(), bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private record Response(int status, String json) {}
}
