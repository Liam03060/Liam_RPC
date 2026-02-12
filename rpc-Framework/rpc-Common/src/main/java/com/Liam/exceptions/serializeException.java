package com.Liam.exceptions;

/**
 * @author: Liam
 * @date: 2026-02-11 17:31
 * @desc:
 */
public class serializeException extends RuntimeException{
    public serializeException() {
    }

    public serializeException(String message) {
        super(message);
    }

    public serializeException(Throwable cause) {
        super(cause);
    }

    public serializeException(String s, Object object) {
    }
}
