package com.pulsedesk.ai;

public class HuggingFaceException extends RuntimeException {

    public HuggingFaceException(String message) {
        super(message);
    }

    public HuggingFaceException(String message, Throwable cause) {
        super(message, cause);
    }
}
