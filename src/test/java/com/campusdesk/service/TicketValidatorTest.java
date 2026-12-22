package com.campusdesk.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.campusdesk.core.Category;
import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;
import com.campusdesk.core.Level;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.ValueSource;

class TicketValidatorTest {

    private static String text(int length) {
        return "x".repeat(length);
    }

    private static NewTicket request(String title, String description,
                                     Category category, Level impact, Level urgency) {
        return new NewTicket(title, description, category, impact, urgency);
    }

    private static NewTicket withTitle(String title) {
        return request(title, text(20), Category.NETWORK, Level.HIGH, Level.MEDIUM);
    }

    private static NewTicket withDescription(String description) {
        return request(text(10), description, Category.NETWORK, Level.HIGH, Level.MEDIUM);
    }

    private static void assertRejected(NewTicket ticket) {
        DeskException e = assertThrows(DeskException.class, () -> TicketValidator.validate(ticket));
        assertEquals(ErrorCode.VALIDATION_ERROR, e.getCode());
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 80})
    void titleLengthBoundariesAreAccepted(int length) {
        assertDoesNotThrow(() -> TicketValidator.validate(withTitle(text(length))));
    }

    @Test void titleWithTwoCharactersIsRejected() { assertRejected(withTitle(text(2))); }
    @Test void titleWith81CharactersIsRejected() { assertRejected(withTitle(text(81))); }
    @Test void missingTitleIsRejected() { assertRejected(withTitle(null)); }

    @ParameterizedTest
    @ValueSource(ints = {10, 2000})
    void descriptionLengthBoundariesAreAccepted(int length) {
        assertDoesNotThrow(() -> TicketValidator.validate(withDescription(text(length))));
    }

    @Test void descriptionWith9CharactersIsRejected() { assertRejected(withDescription(text(9))); }
    @Test void descriptionWith2001CharactersIsRejected() { assertRejected(withDescription(text(2001))); }
    @Test void missingDescriptionIsRejected() { assertRejected(withDescription(null)); }

    @Test void missingCategoryIsRejected() {
        assertRejected(request(text(10), text(20), null, Level.HIGH, Level.MEDIUM));
    }

    @Test void missingImpactIsRejected() {
        assertRejected(request(text(10), text(20), Category.NETWORK, null, Level.MEDIUM));
    }

    @Test void missingUrgencyIsRejected() {
        assertRejected(request(text(10), text(20), Category.NETWORK, Level.HIGH, null));
    }
    @Test
    void titleShorterThanThreeCharactersAfterTrimmingIsRejected() {
        assertRejected(withTitle("  ab  "));
    }

    @Test
    void titleOfThreeCharactersAfterTrimmingIsAccepted() {
        assertDoesNotThrow(() -> TicketValidator.validate(withTitle("  abc  ")));
    }

    @Test
    void titleOf80CharactersAfterTrimmingIsAccepted() {
        assertDoesNotThrow(() -> TicketValidator.validate(withTitle(" " + text(80) + " ")));
    }
}