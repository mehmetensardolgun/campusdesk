package com.campusdesk;

import com.campusdesk.core.Category;
import com.campusdesk.core.Level;
import com.campusdesk.core.Priority;
import com.campusdesk.core.Ticket;
import com.campusdesk.core.TicketStatus;
import com.campusdesk.persistence.FileTicketRepository;
import com.campusdesk.persistence.InMemoryTicketRepository;
import com.campusdesk.persistence.InMemoryUserDirectory;
import com.campusdesk.service.TicketRepository;
import com.campusdesk.service.TicketService;
import com.campusdesk.service.UserDirectory;
import com.campusdesk.web.TicketApi;
import com.campusdesk.web.WebServer;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Locale;

/** Measures NFR-01 and NFR-02 (CD-25). Started by hand, not part of the build, because the times depend on the computer. */
public final class PerformanceCheck {
    private static final int WARM_UP = 200;
    private static final String BODY = "{\"title\":\"Printer is broken\",\"description\":\"The printer shows a paper jam\","
            + "\"category\":\"HARDWARE\",\"impact\":\"HIGH\",\"urgency\":\"MEDIUM\"}";

    private PerformanceCheck() {}

    private interface Action {
        void run() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        Runtime runtime = Runtime.getRuntime();
        System.out.printf(Locale.ROOT, "%s | Java %s | %s | %d processors | heap up to %d MB%n", Instant.now(),
                Runtime.version(), System.getProperty("os.name"), runtime.availableProcessors(),
                runtime.maxMemory() / 1024 / 1024);
        boolean dashboard = dashboard();
        boolean submission = submission();
        System.exit(dashboard && submission ? 0 : 1);
    }

    /** NFR-01: 30 queries on 5,000 tickets in memory, 95% within 500 ms. */
    private static boolean dashboard() throws Exception {
        TicketRepository tickets = new InMemoryTicketRepository();
        fill(tickets, 5000);
        TicketService service = new TicketService(tickets, InMemoryUserDirectory.seed(), Clock.systemUTC());
        Action query = () -> service.dashboard("u-agt-1");
        measure(query, WARM_UP);
        return report("NFR-01 dashboard, 5000 tickets", measure(query, 30), 500);
    }

    /** NFR-02: 50 calls of POST /tickets one after the other, starting with 1,000 stored tickets, 95% within 200 ms. */
    private static boolean submission() throws Exception {
        submit(WARM_UP);
        return report("NFR-02 POST /tickets, 1000 stored tickets", submit(50), 200);
    }

    private static double[] submit(int count) throws Exception {
        TicketRepository tickets = new FileTicketRepository(Files.createTempDirectory("campusdesk"));
        fill(tickets, 1000);
        UserDirectory users = InMemoryUserDirectory.seed();
        WebServer server = WebServer.start(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), "check",
                new TicketApi(new TicketService(tickets, users, Clock.systemUTC()), users));
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + server.port() + "/tickets"))
                .header("X-User-Id", "u-req-1").POST(BodyPublishers.ofString(BODY)).build();
        HttpClient client = HttpClient.newHttpClient();
        double[] times = measure(() -> {
            HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
            if (response.statusCode() != 201) {
                throw new IllegalStateException("status " + response.statusCode());
            }
        }, count);
        server.stop();
        if (tickets.findAll().size() != 1000 + count) {
            throw new IllegalStateException("not every ticket was stored");
        }
        return times;
    }

    /** Tickets in all statuses, some of them overdue. */
    private static void fill(TicketRepository tickets, int count) {
        Instant now = Instant.now();
        TicketStatus[] statuses = TicketStatus.values();
        for (int i = 0; i < count; i++) {
            Priority priority = Priority.values()[i % 4];
            Instant createdAt = now.minus(Duration.ofHours(i % 200));
            Ticket ticket = new Ticket(tickets.nextId(), "Ticket number " + i, "Synthetic description for the measurement",
                    Category.OTHER, Level.LOW, Level.LOW, priority, "u-req-1", createdAt,
                    createdAt.plus(Duration.ofHours(8)), createdAt.plus(Duration.ofHours(72)));
            ticket.setStatus(statuses[i % statuses.length]);
            if (ticket.getStatus() == TicketStatus.RESOLVED || ticket.getStatus() == TicketStatus.CLOSED) {
                ticket.setResolvedAt(createdAt.plus(Duration.ofHours(5)));
            }
            tickets.save(ticket);
        }
    }

    private static double[] measure(Action action, int count) throws Exception {
        double[] milliseconds = new double[count];
        for (int i = 0; i < count; i++) {
            long start = System.nanoTime();
            action.run();
            milliseconds[i] = (System.nanoTime() - start) / 1_000_000.0;
        }
        return milliseconds;
    }

    private static boolean report(String name, double[] times, int limit) {
        Arrays.sort(times);
        double p95 = times[(int) Math.ceil(times.length * 0.95) - 1];
        boolean passed = p95 <= limit;
        System.out.printf(Locale.ROOT, "%s | %d calls | median %.1f ms | p95 %.1f ms | max %.1f ms | limit %d ms | %s%n",
                name, times.length, times[times.length / 2], p95, times[times.length - 1], limit, passed ? "PASSED" : "FAILED");
        return passed;
    }
}
