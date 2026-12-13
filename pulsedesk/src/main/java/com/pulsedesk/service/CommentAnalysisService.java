package com.pulsedesk.service;

import com.pulsedesk.ai.CommentAnalysis;
import com.pulsedesk.ai.HuggingFaceClient;
import com.pulsedesk.ai.HuggingFaceException;
import com.pulsedesk.model.Comment;
import com.pulsedesk.model.Ticket;
import com.pulsedesk.repository.CommentRepository;
import com.pulsedesk.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentAnalysisService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final HuggingFaceClient huggingFaceClient;
    private final TransactionTemplate transactionTemplate;
    private final CommentEventPublisher commentEventPublisher;

    @Async
    public void analyze(Long commentId, String text) {
        try {
            CommentAnalysis analysis = huggingFaceClient.analyze(text);
            transactionTemplate.executeWithoutResult(status -> saveAnalysis(commentId, analysis));
        } catch (HuggingFaceException e) {
            log.warn("AI analysis failed for comment {}: {}", commentId, e.getMessage());
            transactionTemplate.executeWithoutResult(status -> findComment(commentId).markAnalysisFailed());
        }
        commentEventPublisher.publishAnalysisFinished(commentId);
    }

    private void saveAnalysis(Long commentId, CommentAnalysis analysis) {
        Comment comment = findComment(commentId);
        comment.markAnalysisCompleted();

        if (!analysis.createTicket()) {
            log.info("Comment {} -> no ticket", commentId);
            return;
        }

        Ticket ticket = ticketRepository.save(new Ticket(
                analysis.title(), analysis.category(), analysis.priority(), analysis.summary(), comment));
        log.info("Comment {} -> ticket {} ({}, {})",
                commentId, ticket.getId(), ticket.getCategory(), ticket.getPriority());
    }

    private Comment findComment(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalStateException("Comment " + commentId + " does not exist"));
    }
}
