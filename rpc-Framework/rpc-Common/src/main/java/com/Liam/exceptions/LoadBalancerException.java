package com.Liam.exceptions;

/**
 * @author: Liam
 * @date: 2026-02-24 16:26
 * @desc:
 */
public class LoadBalancerException extends RuntimeException {
    public LoadBalancerException(){

    }

    public LoadBalancerException(String message){
        super(message);
    }
}
