package com.Liam.impl;

import com.Liam.helloRpc;

public class helloRpcImpl implements helloRpc {

    @Override
    public String sayHi(String msg) {
        return "Consumer:" + msg;
    }
}
