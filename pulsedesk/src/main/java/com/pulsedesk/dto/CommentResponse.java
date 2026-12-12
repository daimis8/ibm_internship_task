package com.pulsedesk.dto;

import com.pulsedesk.model.AnalysisStatus;
import com.pulsedesk.model.Comment;
import com.pulsedesk.model.Ticket;

import java.time.Instant;

public record CommentResponse(
        Long id,
        String text,
        AnalysisStatus analysisStatus,
        Instant createdAt,
        TicketResponse ticket
) {
    public static CommentResponse from(Comment comment) {
        return from(comment, null);
    }

    public static CommentResponse from(Comment comment, Ticket ticket) {
        return new CommentResponse(
                comment.getId(),
                comment.getText(),
                comment.getAnalysisStatus(),
                comment.getCreatedAt(),
                ticket == null ? null : TicketResponse.from(ticket));
    }
}
