package com.campusdesk;

import com.campusdesk.web.WebServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Map;

/** Starts CampusDesk. The port comes from the environment variable PORT (default 8080). */
public final class App {
    private App() {}

    public static void main(String[] args) throws IOException {
        WebServer server = WebServer.start(new InetSocketAddress(port(System.getenv())), version());
        System.out.println("CampusDesk " + version() + " is running on port " + server.port());
    }

    static int port(Map<String, String> environment) {
        return Integer.parseInt(environment.getOrDefault("PORT", "8080"));
    }

    /** The version is written into the jar by Maven; it is missing when the classes run without the jar. */
    private static String version() {
        String version = App.class.getPackage().getImplementationVersion();
        return version == null ? "dev" : version;
    }
}
