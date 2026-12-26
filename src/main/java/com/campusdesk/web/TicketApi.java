package com.campusdesk.web;

import com.campusdesk.core.Category;
import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;
import com.campusdesk.core.Level;
import com.campusdesk.core.Ticket;
import com.campusdesk.service.NewTicket;
import com.campusdesk.service.TicketService;
import com.campusdesk.service.UserDirectory;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Translates HTTP requests under /tickets into calls of the TicketService. */
public final class TicketApi {
    private static final Pattern ACTION = Pattern.compile("/tickets/([^/]+)/(assign|start|resolve)");

    private final TicketService service;
    private final UserDirectory users;

    public TicketApi(TicketService service, UserDirectory users) {
        this.service = service;
        this.users = users;
    }

    /** NFR-05: the identity is simulated, the header X-User-Id names the user. */
    Response answer(String method, String path, String userId, String body) {
        if (userId == null || users.find(userId).isEmpty()) {
            return Response.error(401, "UNAUTHENTICATED");
        }
        boolean create = path.equals("/tickets");
        Matcher action = ACTION.matcher(path);
        if (!create && !action.matches()) {
            return Response.error(404, "NOT_FOUND");
        }
        if (!method.equals("POST")) {
            return Response.error(405, "METHOD_NOT_ALLOWED");
        }
        try {
            Map<String, String> input = read(body);
            if (create) {
                return new Response(201, TicketJson.write(service.create(userId, newTicket(input))));
            }
            String ticketId = action.group(1);
            Ticket ticket = switch (action.group(2)) {
                case "assign" -> service.assign(userId, ticketId, input.get("assigneeId"), version(input));
                case "resolve" -> service.resolve(userId, ticketId, input.get("note"), version(input));
                default -> service.startWork(userId, ticketId, version(input));
            };
            return new Response(200, TicketJson.write(ticket));
        } catch (DeskException e) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", e.getCode().name());
            error.put("message", e.getMessage());
            return new Response(e.getCode().httpStatus(), Json.write(error));
        }
    }

    private static Map<String, String> read(String body) {
        try {
            return Json.read(body);
        } catch (IllegalArgumentException e) {
            throw new DeskException(ErrorCode.VALIDATION_ERROR, "the request body must be a flat JSON object");
        }
    }

    private static NewTicket newTicket(Map<String, String> input) {
        return new NewTicket(input.get("title"), input.get("description"),
                choice(Category.class, input.get("category")), choice(Level.class, input.get("impact")),
                choice(Level.class, input.get("urgency")));
    }

    /** Returns null for a missing or unknown name, the service rejects this as a missing field. */
    private static <E extends Enum<E>> E choice(Class<E> type, String name) {
        for (E value : type.getEnumConstants()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }

    private static long version(Map<String, String> input) {
        try {
            return Long.parseLong(input.get("version"));
        } catch (NumberFormatException e) {
            throw new DeskException(ErrorCode.VALIDATION_ERROR, "version must be a number");
        }
    }
}
