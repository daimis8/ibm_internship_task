package com.pulsedesk.controller;

import com.pulsedesk.dto.CommentResponse;
import com.pulsedesk.dto.CreateCommentRequest;
import com.pulsedesk.service.CommentEventPublisher;
import com.pulsedesk.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final CommentEventPublisher commentEventPublisher;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CommentResponse create(@Valid @RequestBody CreateCommentRequest request) {
        return commentService.create(request.text());
    }

    @GetMapping
    public List<CommentResponse> list() {
        return commentService.findAll();
    }

    @GetMapping(path = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter events() {
        return commentEventPublisher.subscribe();
    }
}
