package com.campusdesk.web;

import com.campusdesk.core.Ticket;
import java.util.LinkedHashMap;
import java.util.Map;

/** The JSON form in which the API returns a ticket. */
final class TicketJson {
    private TicketJson() {}

    static String write(Ticket t) {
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
        return Json.write(fields);
    }
}
