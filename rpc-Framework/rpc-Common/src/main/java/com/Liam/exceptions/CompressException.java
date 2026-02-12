package com.Liam.exceptions;

/**
 * @author: Liam
 * @date: 2026-02-12 16:56
 * @desc:
 */
public class CompressException extends RuntimeException {
    public CompressException() {
    }

    public CompressException(String message) {
        super(message);
    }

    public CompressException(Throwable cause) {
        super(cause);
    }
}
