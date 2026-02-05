package com.Liam;

import com.Liam.discovery.Registry;
import com.Liam.discovery.RegistryConfig;
import com.Liam.exceptions.NetworkException;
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

        // 1. classLoader 加载代理类 2. 接口数组 代理实现哪些接口 invocationHandler 方法拦截逻辑
        Object helloProxy = Proxy.newProxyInstance(classLoader, classes, new InvocationHandler(){
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                //调用sayhi方法 会走进这个代码段中
                //我们已经知道method args
                System.out.println("hello proxy");

                //发现服务 从注册中心寻找一个可用的服务
                //传入一个服务的名字 返回ip 端口
                InetSocketAddress address = registry.lookup(interfaceRef.getName());

                if (log.isDebugEnabled()){
                    log.debug("service provider find 【{}】service available ip【{}】", interfaceRef.getName(), address.getAddress());
                }

                //使用netty链接服务器 发送调用的服务的名字 方法名字 参数列表 得到结果
                Channel channel = rpcBootstrap.CHANNEL_CACHE.get(address);

                //Get a channel
                if (channel == null){
                    //await方法 会阻塞等待连接成功再返回 提供了异步处理逻辑
                    //channel = nettyBootStrapInitializer.getBootstrap().connect(address).await().channel();
                    CompletableFuture<Channel> completableFuture = new CompletableFuture();
                    nettyBootStrapInitializer.getBootstrap().connect(address).addListener((ChannelFutureListener) promise->{
                        if (promise.isDone()){
                            //异步的 已经完成
                            if(log.isDebugEnabled()){
                                log.debug("Connected with 【{}】successfully", address);
                            }
                            completableFuture.complete(promise.channel());
                        }else if (!promise.isSuccess()){
                            completableFuture.completeExceptionally(promise.cause());
                        }
                    });

                    //阻塞获取channel
                    channel = completableFuture.get(3, TimeUnit.SECONDS);
                    //缓存channel
                    rpcBootstrap.CHANNEL_CACHE.put(address, channel);
                }

                if (channel == null){
                    throw new NetworkException("Occur an exception when get a channel.");
                }

                /*
                //同步策略
                ChannelFuture channelFuture = channel.writeAndFlush(new Object());
                //返回结果
                if(channelFuture.isDone()){
                    Object object = channelFuture.get();
                }else if (!channelFuture.isDone()){
                    Throwable cause = channelFuture.cause();
                    throw new RuntimeException(cause);
                }*/
                //异步策略
                CompletableFuture<Object> completableFuture = new CompletableFuture<>();
                 channel.writeAndFlush(Unpooled.copiedBuffer("hello".getBytes(StandardCharsets.UTF_8))).addListener((ChannelFutureListener) promise->{
                     //一旦数据被写 promise完成了
                     //我们想要服务端的返回值
                 /*                     if (promise.isDone()){
                         completableFuture.complete(promise.getNow());
                         //异步的 已经完成
                         if(log.isDebugEnabled()){
                             log.debug("connected with 【{}】successfully",address);
                         }
                         completableFuture.complete(promise.channel());
                     }*/
                     if (!promise.isSuccess()){
                         completableFuture.completeExceptionally(promise.cause());
                     }
                });
                //Object object = completableFuture.get(3, TimeUnit.SECONDS);
                return null;
            }
        });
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
