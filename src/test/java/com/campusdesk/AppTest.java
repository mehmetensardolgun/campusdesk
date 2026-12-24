package com.campusdesk;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
