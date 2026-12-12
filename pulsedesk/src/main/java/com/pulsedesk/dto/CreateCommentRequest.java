package com.pulsedesk.dto;

import com.pulsedesk.model.Comment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
        @NotBlank(message = "text must not be empty")
        @Size(max = Comment.MAX_TEXT_LENGTH, message = "text must be at most {max} characters")
        String text
) {}
