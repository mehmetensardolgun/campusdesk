package com.campusdesk.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.campusdesk.persistence.FileTicketRepository;
import com.campusdesk.service.TicketService;
import com.campusdesk.testutil.Fixtures;
import com.campusdesk.testutil.MutableClock;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The scenarios of section 10 of the SRS, from the HTTP request to the file. The day starts at T0, 09:00. */
class AcceptanceScenariosTest {
    private static final String ADA = Fixtures.REQ1, BEN = Fixtures.REQ2, CEM = Fixtures.AGT1, DENIZ = Fixtures.AGT2,
            ELIF = Fixtures.SUP;
    private static final String NETWORK_DOWN = """
            {"title": "No network in lab 2", "description": "None of the computers in lab 2 has a connection.",
             "category": "NETWORK", "impact": "HIGH", "urgency": "HIGH"}""";

    @TempDir
    Path folder;
    private final MutableClock clock = new MutableClock(Fixtures.T0);
    private WebServer server;

    @BeforeEach
    void start() throws Exception {
        TicketService service = new TicketService(new FileTicketRepository(folder), Fixtures.users(), clock);
        server = WebServer.start(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), "test",
                new TicketApi(service, Fixtures.users()));
    }

    @AfterEach
    void stop() {
        server.stop();
    }

    private HttpResponse<String> send(String method, String path, String user, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + server.port() + path))
                .header("X-User-Id", user).method(method, BodyPublishers.ofString(body)).build();
        return HttpClient.newHttpClient().send(request, BodyHandlers.ofString());
    }

    private static String field(String name, HttpResponse<String> response) {
        return Json.read(response.body()).get(name);
    }

    private static void assertStatus(String expected, HttpResponse<String> response) {
        assertEquals(expected, field("status", response));
    }

    private static void assertRefused(String code, HttpResponse<String> response) {
        assertEquals(code, field("error", response));
    }

    private HttpResponse<String> assign(String user, String ticket, String agent) throws Exception {
        return send("POST", "/tickets/" + ticket + "/assign", user,
                "{\"assigneeId\": \"" + agent + "\", \"version\": 0}");
    }

    private HttpResponse<String> resolve(String ticket, String note) throws Exception {
        return send("POST", "/tickets/" + ticket + "/resolve", CEM, "{\"note\": \"" + note + "\", \"version\": 2}");
    }

    @Test
    void s1FromTheReportToTheResolvedTicket() throws Exception {
        HttpResponse<String> created = send("POST", "/tickets", ADA, NETWORK_DOWN);
        assertStatus("NEW", created);
        assertEquals("P1", field("priority", created));
        assertEquals("2026-11-02T10:00:00Z", field("firstResponseDue", created));
        assertEquals("2026-11-02T13:00:00Z", field("resolutionDue", created));
        String id = field("id", created);

        clock.advance(Duration.ofMinutes(10));
        assertStatus("ASSIGNED", assign(ELIF, id, CEM));

        clock.advance(Duration.ofMinutes(10));
        assertRefused("FORBIDDEN", send("POST", "/tickets/" + id + "/start", DENIZ, "{\"version\": 1}"));
        assertStatus("IN_PROGRESS", send("POST", "/tickets/" + id + "/start", CEM, "{\"version\": 1}"));

        clock.advance(Duration.ofMinutes(100));
        assertRefused("VALIDATION_ERROR", resolve(id, "Done"));
        assertStatus("IN_PROGRESS", send("GET", "/tickets/" + id, ADA, ""));
        assertStatus("RESOLVED", resolve(id, "Replaced the broken switch"));

        stop();
        start(); // The program is restarted, Ada still sees the solution.
        HttpResponse<String> seenByAda = send("GET", "/tickets/" + id, ADA, "");
        assertStatus("RESOLVED", seenByAda);
        assertEquals("Replaced the broken switch", field("resolutionNote", seenByAda));
    }

    @Test
    void s2TheAgentAlreadyHasEnoughToDo() throws Exception {
        for (int i = 1; i <= 6; i++) {
            send("POST", "/tickets", ADA, NETWORK_DOWN);
        }
        for (int i = 1; i <= 5; i++) {
            assertStatus("ASSIGNED", assign(ELIF, "T-000" + i, CEM));
        }

        assertRefused("WORKLOAD_LIMIT", assign(ELIF, "T-0006", CEM));
        assertRefused("VALIDATION_ERROR", assign(ELIF, "T-0006", ADA));
        assertRefused("FORBIDDEN", assign(ADA, "T-0006", DENIZ));
        assertStatus("NEW", send("GET", "/tickets/T-0006", ADA, ""));

        assertStatus("ASSIGNED", assign(ELIF, "T-0006", DENIZ));
    }

    /** S-3 starts with a ticket that Cem resolved on Monday at 10:00. */
    private String ticketResolvedAtTen() throws Exception {
        String id = field("id", send("POST", "/tickets", ADA, NETWORK_DOWN));
        assign(ELIF, id, CEM);
        send("POST", "/tickets/" + id + "/start", CEM, "{\"version\": 1}");
        clock.advance(Duration.ofHours(1));
        assertStatus("RESOLVED", resolve(id, "Replaced the broken switch"));
        return id;
    }

    /** Sends the version that the user sees, as the page does. */
    private HttpResponse<String> change(String user, String ticket, String action, String fields) throws Exception {
        String version = field("version", send("GET", "/tickets/" + ticket, ADA, ""));
        return send("POST", "/tickets/" + ticket + "/" + action, user, "{" + fields + "\"version\": " + version + "}");
    }

    @Test
    void s3TheProblemComesBack() throws Exception {
        String id = ticketResolvedAtTen();

        clock.advance(Duration.ofHours(24));
        assertRefused("FORBIDDEN", change(BEN, id, "reopen", ""));
        HttpResponse<String> reopened = change(ADA, id, "reopen", "");
        assertStatus("IN_PROGRESS", reopened);
        assertEquals(CEM, field("assigneeId", reopened));
        assertEquals("1", field("reopenCount", reopened));

        assertStatus("RESOLVED", change(CEM, id, "resolve", "\"note\": \"Replaced the second switch\", "));
        clock.advance(Duration.ofHours(72)); // Exactly at the limit it is still allowed.
        assertEquals("2", field("reopenCount", change(ADA, id, "reopen", "")));

        assertStatus("RESOLVED", change(CEM, id, "resolve", "\"note\": \"Replaced the network cable\", "));
        assertRefused("REOPEN_NOT_ALLOWED", change(ADA, id, "reopen", ""));
        assertStatus("RESOLVED", send("GET", "/tickets/" + id, ADA, ""));
    }

    @Test
    void s3OneSecondTooLate() throws Exception {
        String id = ticketResolvedAtTen();
        clock.advance(Duration.ofHours(72).plusSeconds(1));
        assertRefused("REOPEN_NOT_ALLOWED", change(ADA, id, "reopen", ""));
        assertStatus("RESOLVED", send("GET", "/tickets/" + id, ADA, ""));
    }
}
