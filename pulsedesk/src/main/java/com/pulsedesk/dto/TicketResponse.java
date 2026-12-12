package com.pulsedesk.dto;

import com.pulsedesk.model.Category;
import com.pulsedesk.model.Priority;
import com.pulsedesk.model.Ticket;

import java.time.Instant;

public record TicketResponse(
        Long id,
        String title,
        Category category,
        Priority priority,
        String summary,
        Long commentId,
        Instant createdAt
) {
    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getSummary(),
                ticket.getComment().getId(),
                ticket.getCreatedAt());
    }
}
