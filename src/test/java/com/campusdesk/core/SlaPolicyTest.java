package com.campusdesk.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SlaPolicyTest {

    @ParameterizedTest
    @CsvSource({"P1,1", "P2,4", "P3,8", "P4,24"})
    void firstResponseTargetPerPriority(Priority priority, long hours) {
        assertEquals(Duration.ofHours(hours), SlaPolicy.firstResponse(priority));
    }

    @ParameterizedTest
    @CsvSource({"P1,4", "P2,24", "P3,72", "P4,120"})
    void resolutionTargetPerPriority(Priority priority, long hours) {
        assertEquals(Duration.ofHours(hours), SlaPolicy.resolution(priority));
    }
}