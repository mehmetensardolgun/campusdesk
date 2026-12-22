package com.campusdesk.service;

import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;

public final class TicketValidator {
    // SR-01 limits in characters. The title is measured after trimming (SRS 4.6.3).
    private static final int TITLE_MIN = 3;
    private static final int TITLE_MAX = 80;
    private static final int DESCRIPTION_MIN = 10;
    private static final int DESCRIPTION_MAX = 2000;

    private TicketValidator() {}

    public static void validate(NewTicket request) {
        requireLength("title", trimmed(request.title()), TITLE_MIN, TITLE_MAX);
        requireLength("description", request.description(), DESCRIPTION_MIN, DESCRIPTION_MAX);
        requirePresent("category", request.category());
        requirePresent("impact", request.impact());
        requirePresent("urgency", request.urgency());
    }

    private static String trimmed(String value) {
        return value == null ? null : value.trim();
    }

    private static void requireLength(String field, String value, int min, int max) {
        if (value == null || value.length() < min || value.length() > max) {
            throw invalid(field + " must be " + min + " to " + max + " characters");
        }
    }

    private static void requirePresent(String field, Object value) {
        if (value == null) {
            throw invalid(field + " is required");
        }
    }

    private static DeskException invalid(String message) {
        return new DeskException(ErrorCode.VALIDATION_ERROR, message);
    }
}