package com.Liam.discovery;

import com.Liam.ServiceConfig;

import java.net.InetSocketAddress;

/**
 * @author: Liam
 * @date: 2026-02-04 12:34
 * @desc:
 */
public class abstractRegistry implements Registry {

    @Override
    public void register(ServiceConfig<?> serviceConfig) {

    }

    @Override
    public InetSocketAddress lookup(String name) {
        return null;
    }
}
