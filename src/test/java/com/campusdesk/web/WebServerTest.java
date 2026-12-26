package com.campusdesk.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.campusdesk.persistence.InMemoryTicketRepository;
import com.campusdesk.service.TicketService;
import com.campusdesk.testutil.Fixtures;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Clock;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WebServerTest {

    private static final String MARKER = "SECRET-MARKER-4711";
    private static final Logger LOGGER = Logger.getLogger(WebServer.class.getName());

    private final List<String> log = new CopyOnWriteArrayList<>();
    private final Handler logCollector = new Handler() {
        @Override
        public void publish(LogRecord entry) {
            log.add(entry.getMessage());
        }

        @Override
        public void flush() { }

        @Override
        public void close() { }
    };
    private WebServer server;

    @BeforeEach
    void startServer() throws IOException {
        LOGGER.addHandler(logCollector);
        // Port 0: the operating system picks a free port, so the test never collides with a running application.
        server = WebServer.start(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), "1.2.3",
                new TicketApi(new TicketService(new InMemoryTicketRepository(), Fixtures.users(), Clock.systemUTC()),
                        Fixtures.users()));
    }

    @AfterEach
    void stopServer() {
        server.stop();
        LOGGER.removeHandler(logCollector);
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        URI uri = URI.create("http://127.0.0.1:" + server.port() + path);
        HttpRequest request = HttpRequest.newBuilder(uri).method(method, BodyPublishers.ofString(body)).build();
        return HttpClient.newHttpClient().send(request, BodyHandlers.ofString());
    }

    @Test
    void healthReturnsUpAndVersionWithoutCredentials() throws Exception {
        HttpResponse<String> response = send("GET", "/health", "");
        assertEquals(200, response.statusCode());
        assertEquals("{\"status\":\"UP\",\"version\":\"1.2.3\"}", response.body());
        assertEquals("application/json", response.headers().firstValue("Content-Type").orElse("missing"));
    }

    @Test
    void healthAcceptsOnlyGet() throws Exception {
        assertEquals(405, send("POST", "/health", "").statusCode());
    }

    @Test
    void otherPathsAreNotFound() throws Exception {
        assertEquals(404, send("GET", "/index", "").statusCode());
        assertEquals(404, send("GET", "/healthy", "").statusCode());
    }

    @Test
    void pageWithTheTicketFormIsServedWithoutCredentials() throws Exception {
        HttpResponse<String> response = send("GET", "/", "");
        assertEquals(200, response.statusCode());
        assertEquals("text/html; charset=utf-8", response.headers().firstValue("Content-Type").orElse("missing"));
        for (String field : List.of("title", "description", "category", "impact", "urgency")) {
            assertTrue(response.body().contains("name=\"" + field + "\""), field);
        }
    }

    @Test
    void pageAcceptsOnlyGet() throws Exception {
        assertEquals(405, send("POST", "/", "").statusCode());
    }

    @Test
    void requestIsLoggedWithMethodPathAndStatus() throws Exception {
        send("GET", "/health", "");
        assertEquals(List.of("GET /health 200"), log);
    }

    @Test
    void logDoesNotContainBodyOrQuery() throws Exception {
        send("POST", "/health?text=" + MARKER, "{\"description\":\"" + MARKER + "\"}");
        assertEquals(1, log.size());
        assertFalse(log.get(0).contains(MARKER));
    }
}
