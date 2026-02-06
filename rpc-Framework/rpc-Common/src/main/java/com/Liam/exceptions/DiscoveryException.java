package com.Liam.exceptions;

/**
 * @author: Liam
 * @date: 2026-02-04 13:12
 * @desc:
 */
public class DiscoveryException extends RuntimeException{

    public DiscoveryException() {
    }

    public DiscoveryException(String message) {
        super(message);
    }

    public DiscoveryException(Throwable cause) {
        super(cause);
    }
}
