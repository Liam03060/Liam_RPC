package com.Liam.exceptions;

/**
 * @author: Liam
 * @date: 2026-02-04 11:12
 * @desc:
 */
public class NetworkException extends RuntimeException {
    public NetworkException() {
    }

    public NetworkException(String message) {
        super(message);
    }

    public NetworkException(Throwable cause) {
        super(cause);
    }
}
