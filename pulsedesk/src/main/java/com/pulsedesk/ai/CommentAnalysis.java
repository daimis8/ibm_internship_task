package com.pulsedesk.ai;

import com.pulsedesk.model.Category;
import com.pulsedesk.model.Priority;

public record CommentAnalysis(
        boolean createTicket,
        String title,
        Category category,
        Priority priority,
        String summary
) {
    public static CommentAnalysis noTicket() {
        return new CommentAnalysis(false, null, null, null, null);
    }
}
