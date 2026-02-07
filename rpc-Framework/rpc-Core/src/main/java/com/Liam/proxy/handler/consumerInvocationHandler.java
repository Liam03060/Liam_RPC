package com.Liam.proxy.handler;

import com.Liam.discovery.Registry;
import com.Liam.exceptions.DiscoveryException;
import com.Liam.exceptions.NetworkException;
import com.Liam.nettyBootStrapInitializer;
import com.Liam.rpcBootstrap;
import com.Liam.transport.message.RequestPayload;
import com.Liam.transport.message.RpcRequest;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import com.Liam.rpcEnum.requestType;

/**
 * @author: Liam
 * @date: 2026-02-06 13:13
 * @desc:封装客户端通讯的基本逻辑 远程调用的过程封装在invoke方法中
 * 发现可用服务 建立连接 发送请求 得到结果
 */
@Slf4j
public class consumerInvocationHandler implements InvocationHandler {

    //need a registry
    private final Registry registry;

    //接口
    private final Class<?> interfaceRef;

    public consumerInvocationHandler(Registry registry, Class<?> interfaceRef) {
        this.registry = registry;
        this.interfaceRef = interfaceRef;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            //调用sayhi方法 会走进这个代码段中
            //我们已经知道method args
            System.out.println("hello proxy");

            //1. 发现服务 从注册中心寻找一个可用的服务
            //传入一个服务的名字 返回ip 端口
            InetSocketAddress address = registry.lookup(interfaceRef.getName());
            if (log.isDebugEnabled()){
                log.debug("service provider find 【{}】service available ip【{}】", interfaceRef.getName(), address.getAddress());
            }

            //2.尝试从缓存中获取一个通道 使用netty链接服务器 发送调用的服务的名字 方法名字 参数列表 得到结果
            Channel channel = getAvailableChannel(address);
            if (log.isDebugEnabled()){
                log.debug("get address and channel connected with [{}]", address);
            }

            //todo 3. 封装报文
        RequestPayload requestPayload = RequestPayload.builder()
                .interfaceName(interfaceRef.getName())
                .methodName(method.getName())
                .parameterType(method.getParameterTypes())
                .parameterValue(args)
                .returnType(method.getReturnType())
                .build();


        RpcRequest rpcRequest = RpcRequest.builder()
                .requestId(1L)
                .compressType((byte) 1)
                .requestType(requestType.REQUEST.getId())
                .serialiseType((byte) 1)
                .requestPayload(requestPayload)
                .build();

        //todo 4. 写出报文
            //异步策略
            CompletableFuture<Object> completableFuture = new CompletableFuture<>();
            //将CompletableFuture暴漏出去
            rpcBootstrap.PENDING_REQUEST.put(1L, completableFuture);

            //写出一个请求 进入pipeline 执行出栈操作 第一个出栈程序一定是请求对象转化成二进制报文
            channel.writeAndFlush(rpcRequest).addListener((ChannelFutureListener) promise->{
                if (!promise.isSuccess()){
                    completableFuture.completeExceptionally(promise.cause());
                }
            });
            //Object object = completableFuture.get(3, TimeUnit.SECONDS);
            //如果没有地方放completableFuture会阻塞 等待complete方法的执行
            //在netty中pipeline中调用 complete
            //5. 获得响应的结果
            return completableFuture.get(3,TimeUnit.SECONDS);
        }

    private Channel getAvailableChannel(InetSocketAddress address) {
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
            try {
                channel = completableFuture.get(3, TimeUnit.SECONDS);
            } catch (InterruptedException | TimeoutException | ExecutionException e) {
                log.error("Occur an exception when getting a channel.",e);
                throw new DiscoveryException(e);
            }

            //缓存channel
            rpcBootstrap.CHANNEL_CACHE.put(address, channel);
        }

        if (channel == null){
            throw new NetworkException("Occur an exception when get a channel.");
        }

        return channel;
    }
}
