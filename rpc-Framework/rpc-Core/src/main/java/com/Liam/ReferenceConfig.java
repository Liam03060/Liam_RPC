package com.Liam;

import com.Liam.discovery.Registry;
import com.Liam.discovery.RegistryConfig;
import com.Liam.exceptions.NetworkException;
import com.Liam.proxy.handler.consumerInvocationHandler;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * @author: Liam
 * @date: 2026-02-04 11:44
 * @desc:
 */
@Slf4j
public class ReferenceConfig<T>{
    private Class<T> interfaceRef;

    private RegistryConfig registryConfig;

    private Registry registry;
    // 分组信息
    private String group;

    public void setInterface(Class<T> interfaceRef) {
        this.interfaceRef = interfaceRef;
    }

    /**
     * 代理设计模式，生成一个api接口的代理对象，helloYrpc.sayHi("你好");
     * @return 代理对象
     * 本地方法 但是实际上查找注册中心 服务地址 netty远程连接 发送请求
     */
    public T get() {
        // 此处一定是使用动态代理完成了一些工作
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        Class<T>[] classes = new Class[]{interfaceRef};

        InvocationHandler invocationHandler = new consumerInvocationHandler(registry,interfaceRef);

        // 1. classLoader 加载代理类 2. 接口数组 代理实现哪些接口 invocationHandler 方法拦截逻辑
        Object helloProxy = Proxy.newProxyInstance(classLoader, classes, invocationHandler);

        return (T) helloProxy;
    }
    public Class<T> getInterface() {
        return interfaceRef;
    }

    public void setInterfaceRef(Class<T> interfaceRef) {
        this.interfaceRef = interfaceRef;
    }

    public Registry getRegistry() {
        return registry;
    }

    public void setRegistry(Registry registry) {
        this.registry = registry;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getGroup() {
        return group;
    }
}
