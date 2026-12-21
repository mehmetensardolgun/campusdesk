package com.campusdesk.core;

import static com.campusdesk.core.TicketStatus.ASSIGNED;
import static com.campusdesk.core.TicketStatus.CANCELLED;
import static com.campusdesk.core.TicketStatus.CLOSED;
import static com.campusdesk.core.TicketStatus.IN_PROGRESS;
import static com.campusdesk.core.TicketStatus.NEW;
import static com.campusdesk.core.TicketStatus.RESOLVED;
import static com.campusdesk.core.TicketStatus.WAITING_FOR_REQUESTER;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class TransitionPolicyTest {

    // The transition table of the SRS (state diagram T1-T9), written out independently of the code.
    private static final Map<TicketStatus, Set<TicketStatus>> ALLOWED = Map.of(
            NEW, EnumSet.of(ASSIGNED, CANCELLED),
            ASSIGNED, EnumSet.of(IN_PROGRESS, CANCELLED),
            IN_PROGRESS, EnumSet.of(WAITING_FOR_REQUESTER, RESOLVED),
            WAITING_FOR_REQUESTER, EnumSet.of(IN_PROGRESS),
            RESOLVED, EnumSet.of(CLOSED, IN_PROGRESS),
            CLOSED, EnumSet.noneOf(TicketStatus.class),
            CANCELLED, EnumSet.noneOf(TicketStatus.class));

    private static Stream<Arguments> pairs(boolean allowed) {
        return Arrays.stream(TicketStatus.values())
                .flatMap(from -> Arrays.stream(TicketStatus.values())
                        .filter(to -> ALLOWED.get(from).contains(to) == allowed)
                        .map(to -> Arguments.of(from, to)));
    }

    static Stream<Arguments> allowedPairs() { return pairs(true); }

    static Stream<Arguments> forbiddenPairs() { return pairs(false); }

    @ParameterizedTest
    @MethodSource("allowedPairs")
    void tableTransitionIsAccepted(TicketStatus from, TicketStatus to) {
        assertDoesNotThrow(() -> TransitionPolicy.require(from, to));
    }

    @ParameterizedTest
    @MethodSource("forbiddenPairs")
    void everyOtherTransitionIsRejected(TicketStatus from, TicketStatus to) {
        DeskException e = assertThrows(DeskException.class, () -> TransitionPolicy.require(from, to));
        assertEquals(ErrorCode.INVALID_TRANSITION, e.getCode());
    }
}