package com.campusdesk.core;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EscalationPolicyTest {
    private static final Instant DUE = Instant.parse("2026-11-02T17:00:00Z");
    private static final Duration FIRST_WAIT = Duration.ofHours(24);

    private static Instant after(Duration d) {
        return DUE.plus(d);
    }

    @Test
    void nothingHappensBeforeTheDeadline() {
        assertEquals(0, EscalationPolicy.stepsDue(DUE, DUE.minusSeconds(3600)));
    }

    @Test
    void nothingHappensJustBeforeTheFirstThreshold() {
        assertEquals(0, EscalationPolicy.stepsDue(DUE, after(FIRST_WAIT).minusSeconds(1)));
    }

    @Test
    void nothingHappensExactlyAtTheFirstThreshold() {
        assertEquals(0, EscalationPolicy.stepsDue(DUE, after(FIRST_WAIT)));
    }

    @Test
    void firstStepComesOneSecondAfterTheThreshold() {
        assertEquals(1, EscalationPolicy.stepsDue(DUE, after(FIRST_WAIT).plusSeconds(1)));
    }

    @Test
    void stillOneStepExactlyTwoHoursLater() {
        assertEquals(1, EscalationPolicy.stepsDue(DUE, after(FIRST_WAIT.plusHours(2))));
    }

    @Test
    void secondStepComesOneSecondAfterTwoHours() {
        assertEquals(2, EscalationPolicy.stepsDue(DUE, after(FIRST_WAIT.plusHours(2)).plusSeconds(1)));
    }

    @Test
    void thirdStepComesAfterFourHours() {
        assertEquals(3, EscalationPolicy.stepsDue(DUE, after(FIRST_WAIT.plusHours(4)).plusSeconds(1)));
    }

    @Test
    void raisingP3GivesP2() {
        assertEquals(Priority.P2, EscalationPolicy.raise(Priority.P3));
    }

    @Test
    void raisingP4GivesP3() {
        assertEquals(Priority.P3, EscalationPolicy.raise(Priority.P4));
    }

    @Test
    void p1StaysP1() {
        assertEquals(Priority.P1, EscalationPolicy.raise(Priority.P1));
    }
}