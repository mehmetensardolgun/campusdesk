package com.campusdesk.service;

import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;

public final class TicketValidator {
    private TicketValidator() {}

    public static void validate(NewTicket request) {
        String title = request.title();
        if (title == null || title.length() < 3 || title.length() > 80) {
            throw invalid("title must be 3 to 80 characters");
        }
        String description = request.description();
        if (description == null || description.length() < 10 || description.length() > 2000) {
            throw invalid("description must be 10 to 2000 characters");
        }
        if (request.category() == null) {
            throw invalid("category is required");
        }
        if (request.impact() == null) {
            throw invalid("impact is required");
        }
        if (request.urgency() == null) {
            throw invalid("urgency is required");
        }
    }

    private static DeskException invalid(String message) {
        return new DeskException(ErrorCode.VALIDATION_ERROR, message);
    }
}