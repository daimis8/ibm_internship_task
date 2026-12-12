package com.pulsedesk.service;

import com.pulsedesk.dto.CommentResponse;
import com.pulsedesk.model.Comment;
import com.pulsedesk.model.Ticket;
import com.pulsedesk.repository.CommentRepository;
import com.pulsedesk.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt");

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final CommentAnalysisService commentAnalysisService;

    public CommentResponse create(String text) {
        Comment comment = commentRepository.save(new Comment(text.trim()));
        commentAnalysisService.analyze(comment.getId(), comment.getText());
        return CommentResponse.from(comment);
    }

    public List<CommentResponse> findAll() {
        Map<Long, Ticket> ticketsByCommentId = ticketRepository.findAll().stream()
                .collect(Collectors.toMap(ticket -> ticket.getComment().getId(), Function.identity()));

        return commentRepository.findAll(NEWEST_FIRST).stream()
                .map(comment -> CommentResponse.from(comment, ticketsByCommentId.get(comment.getId())))
                .toList();
    }
}
