package com.campusdesk;

import com.campusdesk.persistence.FileTicketRepository;
import com.campusdesk.persistence.InMemoryUserDirectory;
import com.campusdesk.service.TicketRepository;
import com.campusdesk.service.TicketService;
import com.campusdesk.service.UserDirectory;
import com.campusdesk.web.TicketApi;
import com.campusdesk.web.WebServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.Map;

/** Starts CampusDesk. Environment: PORT (default 8080) and DATA_DIR, the folder of the ticket files (default data/tickets). */
public final class App {
    /** How often the time-based rules run: overdue flag, escalation and automatic closing. */
    private static final Duration TIMED_RULES_INTERVAL = Duration.ofMinutes(1);

    private App() {}

    public static void main(String[] args) throws IOException {
        UserDirectory users = InMemoryUserDirectory.seed();
        TicketRepository tickets = new FileTicketRepository(dataFolder(System.getenv()));
        TicketService service = new TicketService(tickets, users, Clock.systemUTC());
        WebServer server =
                WebServer.start(new InetSocketAddress(port(System.getenv())), version(), new TicketApi(service, users));
        Timer.start(service::runTimedRules, TIMED_RULES_INTERVAL);
        System.out.println("CampusDesk " + version() + " is running on port " + server.port());
    }

    static int port(Map<String, String> environment) {
        return Integer.parseInt(environment.getOrDefault("PORT", "8080"));
    }

    static Path dataFolder(Map<String, String> environment) {
        return Path.of(environment.getOrDefault("DATA_DIR", "data/tickets"));
    }

    /** The version is written into the jar by Maven; it is missing when the classes run without the jar. */
    private static String version() {
        String version = App.class.getPackage().getImplementationVersion();
        return version == null ? "dev" : version;
    }
}
