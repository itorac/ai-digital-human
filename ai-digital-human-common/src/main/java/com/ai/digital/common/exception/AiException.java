package com.ai.digital.common.exception;

/**
 * ai exception
 */
public class AiException extends RuntimeException {


    public AiException(String message) {
        super(message);
    }

    public AiException(String message, Throwable cause) {
        super(message, cause);
    }

}