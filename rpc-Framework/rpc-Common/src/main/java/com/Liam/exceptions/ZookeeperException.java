package com.Liam.exceptions;

/**
 * @author: Liam
 * @date: 2026-02-03 20:15
 * @desc:
 */
public class ZookeeperException extends RuntimeException{

    public ZookeeperException() {
    }

    public ZookeeperException(String message) {
        super(message);
    }

    public ZookeeperException(Throwable cause) {
        super(cause);
    }
}
