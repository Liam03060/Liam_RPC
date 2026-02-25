package com.Liam.proxy.handler;

import com.Liam.compress.compressorFactory;
import com.Liam.serialize.serializerFactory;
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
import java.util.Date;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.Liam.rpcEnum.requestType;

/**
 * @author: Liam
 * @date: 2026-02-06 13:13
 * @desc: 用户调用接口方法 → 实际被这个代理拦截 → 封装RPC请求 → 发送到远程服务器 → 等待结果 → 返回
 *
 */
@Slf4j
public class consumerInvocationHandler implements InvocationHandler {
    //找到服务提供者在哪台机器 Zookeeper, Nacos, Consul
    private final Registry registry;
    //当前代理的接口类型
    private final Class<?> interfaceRef;
    public consumerInvocationHandler(Registry registry, Class<?> interfaceRef) {
        this.registry = registry;
        this.interfaceRef = interfaceRef;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        //调用 sayhi方法 会走进这个代码段中 我们已经知道method args
        System.out.println("hello proxy");
        System.out.println("interfaceName 为：" + interfaceRef.getName());

        //1. 封装报文
        RequestPayload requestPayload = RequestPayload.builder()
                //调用哪个服务 方法 参数 参数值 返回类型
                .interfaceName(interfaceRef.getName())
                .methodName(method.getName())
                .parameterType(method.getParameterTypes())
                .parameterValue(args)
                .returnType(method.getReturnType())
                .build();

        log.info("封装了payload: ", requestPayload);
        System.out.println("requestPayload为 : " + requestPayload);
        //封装RPC请求对象
        RpcRequest rpcRequest = RpcRequest.builder()
                //requestId 唯一标识请求 用雪花算法进行生成
                .requestId(rpcBootstrap.idGenerator.getId())
                //压缩方式
                .compressType(compressorFactory.getCompressorByType(rpcBootstrap.COMPRESS_TYPE).getCode())
                //请求方式
                .requestType(requestType.NORMAL_REQUEST.getId())
                //序列化方式
                .serialiseType(serializerFactory.getSerialiseByType(rpcBootstrap.SERIALIZE_TYPE).getCode())
                .timeStamp(new Date().getTime())
                .requestPayload(requestPayload)
                .build();

        System.out.println("rpcRequest为 : " + rpcRequest);

        //将请求存入本地线程 需要在合适的时候调用remove方法
        rpcBootstrap.REQUEST_THREAD_LOCAL.set(rpcRequest);
        //2. 服务发现 从注册中心拉取服务列表 并通过客服端负载均衡寻找一个可用服务
        //获取当前配置的负载均衡器 选取可用节点
        InetSocketAddress address = rpcBootstrap.LOAD_BALANCER.selectServerAddress(interfaceRef.getName());
        if (log.isDebugEnabled()) {
            log.debug("发现服务：【{}】ip 端口为：【{}】", interfaceRef.getName(), address.getAddress());
        }

        //2.尝试从缓存中获取一个通道 使用netty链接服务器 发送调用的服务的名字 方法名字 参数列表 得到结果
        Channel channel = getAvailableChannel(address);
        if (log.isDebugEnabled()) {
            log.debug("get address and channel connected with [{}]", address);
        }
        System.out.println("封装完毕并获取到了request: " + rpcRequest);
        //4. 异步策略 写出报文 异步发送 + 同步等待
        CompletableFuture<Object> completableFuture = new CompletableFuture<>();
        //将CompletableFuture暴漏出去
        rpcBootstrap.PENDING_REQUEST.put(rpcRequest.getRequestId(), completableFuture);
        //写出一个请求 进入pipeline 执行出栈操作 第一个出栈程序一定是请求对象转化成二进制报文
        channel.writeAndFlush(rpcRequest).addListener((ChannelFutureListener) promise -> {
            if (!promise.isSuccess()) {
                completableFuture.completeExceptionally(promise.cause());
            }
        });

        //清理threadLocal
        rpcBootstrap.REQUEST_THREAD_LOCAL.remove();
        //如果没有地方放completableFuture会阻塞 等待complete方法的执行
        //在netty中pipeline中调用 complete  requestId 找到 future
        //5. 获得响应的结果 异步实现 + 同步接口 wait response for server
        return completableFuture.get(10, TimeUnit.SECONDS);
    }

    //获取连接
    private Channel getAvailableChannel(InetSocketAddress address) {
        Channel channel = rpcBootstrap.CHANNEL_CACHE.get(address);
        if (channel == null) {
            //await方法 会阻塞等待连接成功再返回 提供了异步处理逻辑
            CompletableFuture<Channel> completableFuture = new CompletableFuture();
            nettyBootStrapInitializer.getBootstrap()
                    //异步连接server
                    .connect(address)
                    .addListener((ChannelFutureListener) promise -> {
                        if (promise.isDone()) {
                            //异步的 已经完成
                            if (log.isDebugEnabled()) {
                                log.debug("Consumer与服务器【{}】连接成功", address);
                            }
                            completableFuture.complete(promise.channel());
                        } else if (!promise.isSuccess()) {
                            completableFuture.completeExceptionally(promise.cause());
                        }
                    });
            //阻塞获取channel
            try {
                channel = completableFuture.get(3, TimeUnit.SECONDS);
            } catch (InterruptedException | TimeoutException | ExecutionException e) {
                log.error("Occur an exception when getting a channel.", e);
                throw new DiscoveryException(e);
            }
            //缓存channel
            rpcBootstrap.CHANNEL_CACHE.put(address, channel);
        }
        if (channel == null) {
            throw new NetworkException("Occur an exception when get a channel.");
        }
        return channel;
    }
}
