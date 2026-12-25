package com.campusdesk.web;

import com.campusdesk.core.DeskException;
import com.campusdesk.core.ErrorCode;
import com.campusdesk.core.Ticket;
import com.campusdesk.service.TicketService;
import com.campusdesk.service.UserDirectory;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Translates HTTP requests under /tickets into calls of the TicketService. */
public final class TicketApi {
    private static final Pattern ACTION = Pattern.compile("/tickets/([^/]+)/(assign|start)");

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
        Matcher action = ACTION.matcher(path);
        if (!action.matches()) {
            return Response.error(404, "NOT_FOUND");
        }
        if (!method.equals("POST")) {
            return Response.error(405, "METHOD_NOT_ALLOWED");
        }
        try {
            Map<String, String> input = read(body);
            String ticketId = action.group(1);
            Ticket ticket = switch (action.group(2)) {
                case "assign" -> service.assign(userId, ticketId, input.get("assigneeId"), version(input));
                default -> service.startWork(userId, ticketId, version(input));
            };
            return new Response(200, Json.write(fields(ticket)));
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

    private static long version(Map<String, String> input) {
        try {
            return Long.parseLong(input.get("version"));
        } catch (NumberFormatException e) {
            throw new DeskException(ErrorCode.VALIDATION_ERROR, "version must be a number");
        }
    }

    private static Map<String, Object> fields(Ticket t) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("id", t.getId());
        fields.put("title", t.getTitle());
        fields.put("description", t.getDescription());
        fields.put("category", t.getCategory());
        fields.put("impact", t.getImpact());
        fields.put("urgency", t.getUrgency());
        fields.put("priority", t.getPriority());
        fields.put("status", t.getStatus());
        fields.put("requesterId", t.getRequesterId());
        fields.put("assigneeId", t.getAssigneeId());
        fields.put("createdAt", t.getCreatedAt());
        fields.put("firstResponseDue", t.getFirstResponseDue());
        fields.put("resolutionDue", t.getResolutionDue());
        fields.put("firstResponseAt", t.getFirstResponseAt());
        fields.put("resolvedAt", t.getResolvedAt());
        fields.put("resolutionNote", t.getResolutionNote());
        fields.put("waitReason", t.getWaitReason());
        fields.put("reopenCount", t.getReopenCount());
        fields.put("overdue", t.isOverdueFlagged());
        fields.put("version", t.getVersion());
        return fields;
    }
}
