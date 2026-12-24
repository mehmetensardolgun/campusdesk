package com.campusdesk.web;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;

/** HTTP entry point of CampusDesk. */
public final class WebServer {
    private final HttpServer server;

    private WebServer(HttpServer server) {
        this.server = server;
    }

    /** RED stub (C16): the server runs, but it knows no address yet and answers 404 to everything. */
    public static WebServer start(InetSocketAddress address, String version) throws IOException {
        HttpServer server = HttpServer.create(address, 0);
        server.start();
        return new WebServer(server);
    }

    public int port() {
        return server.getAddress().getPort();
    }

    public void stop() {
        server.stop(0);
    }
}
