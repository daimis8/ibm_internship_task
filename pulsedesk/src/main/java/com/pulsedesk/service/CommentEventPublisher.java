package com.pulsedesk.service;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class CommentEventPublisher {

    private static final Duration CONNECTION_TIMEOUT = Duration.ofMinutes(30);
    private static final String ANALYSIS_FINISHED_EVENT = "analysis-finished";

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(CONNECTION_TIMEOUT.toMillis());
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(emitter::complete);
        emitter.onError(error -> emitters.remove(emitter));
        emitters.add(emitter);
        return emitter;
    }

    public void publishAnalysisFinished(Long commentId) {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name(ANALYSIS_FINISHED_EVENT).data(commentId));
            } catch (IOException | IllegalStateException e) {
                emitters.remove(emitter);
            }
        }
    }
}
