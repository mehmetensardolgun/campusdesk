package com.campusdesk.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.campusdesk.core.Category;
import com.campusdesk.core.Level;
import com.campusdesk.core.Priority;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.persistence.InMemoryTicketRepository;
import com.campusdesk.service.TicketService;
import com.campusdesk.testutil.Fixtures;
import com.campusdesk.testutil.MutableClock;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TicketApiTest {

    private static final String MARKER = "SECRET-MARKER-4711";
    private static final Logger LOGGER = Logger.getLogger(WebServer.class.getName());

    private final List<String> log = new CopyOnWriteArrayList<>();
    private final Handler logCollector = new Handler() {
        @Override
        public void publish(LogRecord entry) {
            log.add(entry.getMessage() + " " + entry.getThrown());
        }

        @Override
        public void flush() { }

        @Override
        public void close() { }
    };
    private boolean storageBroken;
    private final InMemoryTicketRepository repo = new InMemoryTicketRepository() {
        @Override
        public Optional<Ticket> findById(String id) {
            if (storageBroken) {
                throw new IllegalStateException(MARKER);
            }
            return super.findById(id);
        }
    };
    private WebServer server;

    @BeforeEach
    void startServer() throws IOException {
        LOGGER.addHandler(logCollector);
        TicketService service = new TicketService(repo, Fixtures.users(), new MutableClock(Fixtures.T0));
        server = WebServer.start(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), "1.2.3",
                new TicketApi(service, Fixtures.users()));
    }

    @AfterEach
    void stopServer() {
        server.stop();
        LOGGER.removeHandler(logCollector);
    }

    private HttpResponse<String> send(String method, String path, String userId, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + server.port() + path))
                .method(method, BodyPublishers.ofString(body));
        if (userId != null) {
            request.header("X-User-Id", userId);
        }
        return HttpClient.newHttpClient().send(request.build(), BodyHandlers.ofString());
    }

    private static void assertError(int status, String code, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertEquals(code, Json.read(response.body()).get("error"));
    }

    private void newTicket() {
        repo.save(Fixtures.ticketIn("T-0001", TicketStatus.NEW, Fixtures.REQ1, null, Fixtures.T0));
    }

    private void assignedTicket() {
        repo.save(Fixtures.ticketIn("T-0001", TicketStatus.ASSIGNED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
    }

    private void ticketInProgress() {
        repo.save(Fixtures.ticketIn("T-0001", TicketStatus.IN_PROGRESS, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0));
    }

    @Test
    void requestWithoutUserIsRejected() throws Exception {
        newTicket();
        assertError(401, "UNAUTHENTICATED", send("POST", "/tickets/T-0001/assign", null, "{}"));
    }

    @Test
    void requestOfUnknownUserIsRejected() throws Exception {
        newTicket();
        assertError(401, "UNAUTHENTICATED", send("POST", "/tickets/T-0001/assign", "u-nobody", "{}"));
    }

    @Test
    void supervisorAssignsTicket() throws Exception {
        newTicket();
        HttpResponse<String> response =
                send("POST", "/tickets/T-0001/assign", Fixtures.SUP, "{\"assigneeId\":\"u-agt-1\",\"version\":0}");
        assertEquals(200, response.statusCode());
        assertEquals("ASSIGNED", Json.read(response.body()).get("status"));
        assertEquals("u-agt-1", repo.findById("T-0001").orElseThrow().getAssigneeId());
    }

    @Test
    void assigneeStartsWork() throws Exception {
        assignedTicket();
        HttpResponse<String> response = send("POST", "/tickets/T-0001/start", Fixtures.AGT1, "{\"version\":0}");
        assertEquals(200, response.statusCode());
        assertEquals("IN_PROGRESS", Json.read(response.body()).get("status"));
        assertEquals("1", Json.read(response.body()).get("version"));
    }

    @Test
    void ticketIsReturnedWithItsFields() throws Exception {
        assignedTicket();
        String expected = "{\"id\":\"T-0001\",\"title\":\"Fixture ticket T-0001\","
                + "\"description\":\"Fixture description for ticket T-0001\",\"category\":\"SOFTWARE\","
                + "\"impact\":\"MEDIUM\",\"urgency\":\"MEDIUM\",\"priority\":\"P3\",\"status\":\"IN_PROGRESS\","
                + "\"requesterId\":\"u-req-1\",\"assigneeId\":\"u-agt-1\",\"createdAt\":\"2026-11-02T09:00:00Z\","
                + "\"firstResponseDue\":\"2026-11-02T17:00:00Z\",\"resolutionDue\":\"2026-11-05T09:00:00Z\","
                + "\"firstResponseAt\":\"2026-11-02T09:00:00Z\",\"resolvedAt\":null,\"resolutionNote\":null,"
                + "\"waitReason\":null,\"reopenCount\":0,\"overdue\":false,\"version\":1}";
        assertEquals(expected, send("POST", "/tickets/T-0001/start", Fixtures.AGT1, "{\"version\":0}").body());
    }

    @Test
    void brokenRuleIsReportedWithItsCodeAndStatus() throws Exception {
        assignedTicket();
        assertError(403, "FORBIDDEN", send("POST", "/tickets/T-0001/start", Fixtures.AGT2, "{\"version\":0}"));
        assertError(404, "NOT_FOUND", send("POST", "/tickets/T-9999/start", Fixtures.AGT1, "{\"version\":0}"));
    }

    @Test
    void unreadableBodyIsAValidationError() throws Exception {
        assignedTicket();
        assertError(400, "VALIDATION_ERROR", send("POST", "/tickets/T-0001/start", Fixtures.AGT1, "not json"));
    }

    @Test
    void missingOrWrongVersionIsAValidationError() throws Exception {
        assignedTicket();
        assertError(400, "VALIDATION_ERROR", send("POST", "/tickets/T-0001/start", Fixtures.AGT1, "{}"));
        assertError(400, "VALIDATION_ERROR",
                send("POST", "/tickets/T-0001/start", Fixtures.AGT1, "{\"version\":\"one\"}"));
    }

    @Test
    void actionsAcceptOnlyPost() throws Exception {
        assertError(405, "METHOD_NOT_ALLOWED", send("GET", "/tickets/T-0001/start", Fixtures.AGT1, ""));
    }

    @Test
    void unknownActionIsNotFound() throws Exception {
        assertError(404, "NOT_FOUND", send("POST", "/tickets/T-0001/explode", Fixtures.AGT1, "{}"));
    }

    @Test
    void unexpectedFailureGives500WithoutDetails() throws Exception {
        storageBroken = true;
        HttpResponse<String> response = send("POST", "/tickets/T-0001/start", Fixtures.AGT1, "{\"version\":0}");
        assertError(500, "INTERNAL_ERROR", response);
        assertFalse(response.body().contains(MARKER));
        assertFalse(log.toString().contains(MARKER));
    }

    @Test
    void logDoesNotContainTicketContent() throws Exception {
        repo.save(new Ticket("T-0001", "Title " + MARKER, "Description " + MARKER, Category.OTHER, Level.LOW, Level.LOW,
                Priority.P4, Fixtures.REQ1, Fixtures.T0, Fixtures.T0.plus(Duration.ofHours(24)),
                Fixtures.T0.plus(Duration.ofHours(120))));
        HttpResponse<String> response =
                send("POST", "/tickets/T-0001/assign", Fixtures.SUP, "{\"assigneeId\":\"u-agt-1\",\"version\":0}");
        assertEquals("Title " + MARKER, Json.read(response.body()).get("title"));
        assertEquals(List.of("POST /tickets/T-0001/assign 200 null"), log);
    }

    @Test
    void ticketWithTooShortTitleIsRejected() throws Exception {
        String body = "{\"title\":\"PC\",\"description\":\"The printer shows a paper jam\","
                + "\"category\":\"HARDWARE\",\"impact\":\"LOW\",\"urgency\":\"LOW\"}";
        assertError(400, "VALIDATION_ERROR", send("POST", "/tickets", Fixtures.REQ1, body));
        assertEquals(0, repo.findAll().size());
    }

    @Test
    void requesterCreatesTicket() throws Exception {
        String body = "{\"title\":\"Printer is broken\",\"description\":\"The printer shows a paper jam\","
                + "\"category\":\"HARDWARE\",\"impact\":\"HIGH\",\"urgency\":\"HIGH\"}";
        HttpResponse<String> response = send("POST", "/tickets", Fixtures.REQ1, body);
        assertEquals(201, response.statusCode());
        assertEquals("NEW", Json.read(response.body()).get("status"));
        assertEquals("P1", Json.read(response.body()).get("priority"));
        assertEquals(1, repo.findAll().size());
    }

    @Test
    void ticketWithUnknownOrMissingCategoryIsRejected() throws Exception {
        String start = "{\"title\":\"Printer is broken\",\"description\":\"The printer shows a paper jam\",";
        String end = "\"impact\":\"LOW\",\"urgency\":\"LOW\"}";
        assertError(400, "VALIDATION_ERROR",
                send("POST", "/tickets", Fixtures.REQ1, start + "\"category\":\"BANANA\"," + end));
        assertError(400, "VALIDATION_ERROR", send("POST", "/tickets", Fixtures.REQ1, start + end));
        assertEquals(0, repo.findAll().size());
    }

    @Test
    void logDoesNotContainTheTextOfANewTicket() throws Exception {
        String end = "\"description\":\"My password is " + MARKER + "\","
                + "\"category\":\"ACCOUNT\",\"impact\":\"LOW\",\"urgency\":\"LOW\"}";
        HttpResponse<String> accepted =
                send("POST", "/tickets", Fixtures.REQ1, "{\"title\":\"Locked " + MARKER + "\"," + end);
        assertEquals("Locked " + MARKER, Json.read(accepted.body()).get("title"));
        send("POST", "/tickets", Fixtures.REQ1, "{\"title\":\"PC\"," + end);
        assertEquals(List.of("POST /tickets 201 null", "POST /tickets 400 null"), log);
    }

    @Test
    void assigneeResolvesTicket() throws Exception {
        ticketInProgress();
        HttpResponse<String> response = send("POST", "/tickets/T-0001/resolve", Fixtures.AGT1,
                "{\"note\":\"Replaced the broken switch\",\"version\":0}");
        assertEquals(200, response.statusCode());
        assertEquals("RESOLVED", Json.read(response.body()).get("status"));
        assertEquals("Replaced the broken switch", Json.read(response.body()).get("resolutionNote"));
    }

    @Test
    void resolvingWithTooShortNoteIsRejected() throws Exception {
        ticketInProgress();
        assertError(400, "VALIDATION_ERROR",
                send("POST", "/tickets/T-0001/resolve", Fixtures.AGT1, "{\"note\":\"Done\",\"version\":0}"));
        assertEquals(TicketStatus.IN_PROGRESS, repo.findById("T-0001").orElseThrow().getStatus());
    }

    @Test
    void requesterReadsTheirTicket() throws Exception {
        newTicket();
        HttpResponse<String> response = send("GET", "/tickets/T-0001", Fixtures.REQ1, "");
        assertEquals(200, response.statusCode());
        assertEquals("T-0001", Json.read(response.body()).get("id"));
    }

    @Test
    void ticketOfAnotherRequesterIsForbidden() throws Exception {
        newTicket();
        assertError(403, "FORBIDDEN", send("GET", "/tickets/T-0001", Fixtures.REQ2, ""));
    }

    @Test
    void requesterListsOnlyTheirTickets() throws Exception {
        newTicket();
        repo.save(Fixtures.ticketIn("T-0002", TicketStatus.NEW, Fixtures.REQ2, null, Fixtures.T0));
        HttpResponse<String> response = send("GET", "/tickets", Fixtures.REQ1, "");
        assertEquals(200, response.statusCode());
        assertEquals("[" + TicketJson.write(repo.findById("T-0001").orElseThrow()) + "]", response.body());
    }

    @Test
    void agentSeesTheDashboard() throws Exception {
        newTicket();
        HttpResponse<String> response = send("GET", "/dashboard", Fixtures.AGT1, "");
        assertEquals(200, response.statusCode());
        Map<String, String> figures = Json.read(response.body());
        assertEquals("1", figures.get("NEW"));
        assertEquals("0", figures.get("CLOSED"));
        assertEquals("1", figures.get("P3"));
        assertEquals("0", figures.get("overdue"));
        assertNull(figures.get("averageResolutionHours"));
    }

    @Test
    void requesterMayNotSeeTheDashboard() throws Exception {
        assertError(403, "FORBIDDEN", send("GET", "/dashboard", Fixtures.REQ1, ""));
    }

    @Test
    void dashboardWithoutUserIsRejected() throws Exception {
        assertError(401, "UNAUTHENTICATED", send("GET", "/dashboard", null, ""));
    }

    @Test
    void requesterReopensTheirTicket() throws Exception {
        resolvedTicket(0);
        HttpResponse<String> response = send("POST", "/tickets/T-0001/reopen", Fixtures.REQ1, "{\"version\":0}");
        assertEquals(200, response.statusCode());
        assertEquals("IN_PROGRESS", Json.read(response.body()).get("status"));
        assertEquals("1", Json.read(response.body()).get("reopenCount"));
    }

    @Test
    void thirdReopeningIsRejected() throws Exception {
        resolvedTicket(2);
        assertError(409, "REOPEN_NOT_ALLOWED",
                send("POST", "/tickets/T-0001/reopen", Fixtures.REQ1, "{\"version\":0}"));
    }

    private void resolvedTicket(int reopenCount) {
        Ticket ticket = Fixtures.ticketIn("T-0001", TicketStatus.RESOLVED, Fixtures.REQ1, Fixtures.AGT1, Fixtures.T0);
        ticket.setResolvedAt(Fixtures.T0);
        ticket.setReopenCount(reopenCount);
        repo.save(ticket);
    }
}
