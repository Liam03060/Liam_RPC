package com.Liam;

import java.util.List;

public class rpcBootstrap {
    //服务提供方相关api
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


    //配置当前暴漏服务使用的协议
    public rpcBootstrap protocol(ProtocolConfig protocolConfig) {
        return this;
    }
    //封装的需要发布的服务
    //将接口 实现注册到服务中心
    public rpcBootstrap publish(ServiceConfig<GreetingService> service) {
        return this;
    }

    //批量发布
    public rpcBootstrap publish(List<ServiceConfig> service) {
        return this;
    }

    //start netty service
    public void start(){

    }

    //服务调用方的相关api
    //拿到相关配置项-注册中心
    //配置reference 调用get方法时 方便生成代理对象
    public rpcBootstrap reference(ReferenceConfig<?> reference) {
        return this;
    }



}
