package com.campusdesk.web;

import com.campusdesk.service.TicketService;
import com.campusdesk.service.UserDirectory;

/** Translates HTTP requests under /tickets into calls of the TicketService. */
public final class TicketApi {

    public TicketApi(TicketService service, UserDirectory users) { }

    Response answer(String method, String path, String userId, String body) {
        return Response.error(404, "NOT_FOUND"); // RED stub (C17): no address is known yet
    }
}
