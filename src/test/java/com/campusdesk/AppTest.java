package com.campusdesk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AppTest {

    @Test
    void portIs8080ByDefault() {
        assertEquals(8080, App.port(Map.of()));
    }

    @Test
    void portIsTakenFromTheEnvironment() {
        assertEquals(9090, App.port(Map.of("PORT", "9090")));
    }

    @Test
    void ticketsAreStoredInTheDataFolderByDefault() {
        assertEquals(Path.of("data/tickets"), App.dataFolder(Map.of()));
    }

    @Test
    void dataFolderIsTakenFromTheEnvironment() {
        assertEquals(Path.of("/data/tickets"), App.dataFolder(Map.of("DATA_DIR", "/data/tickets")));
    }
}
