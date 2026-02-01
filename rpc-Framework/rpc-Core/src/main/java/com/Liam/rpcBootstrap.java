package com.Liam;

public class rpcBootstrap {
    //单例，希望每个应用程序只有一个实例
    //this 是当前实例
    private static rpcBootstrap rpcBootstrap = new rpcBootstrap();

    private rpcBootstrap(){

    }

    public static rpcBootstrap getInstance() {
        return rpcBootstrap;
    }

    //用来定义当前应用的名字
    public rpcBootstrap application(String appName){
        return this;
    }

    //配置注册中心
    public rpcBootstrap registry(RegistryConfig registryConfig) {
        return this;
    }


    public rpcBootstrap protocol(ProtocolConfig protocolConfig) {
        return this;
    }
}
