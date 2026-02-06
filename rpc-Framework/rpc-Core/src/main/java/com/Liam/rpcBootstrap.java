package com.Liam;

import com.Liam.discovery.Registry;
import com.Liam.discovery.RegistryConfig;
import com.Liam.discovery.impl.ZookeeperRegistry;

import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class rpcBootstrap {
    //服务提供方相关api
    //单例，希望每个应用程序只有一个实例
    //this 是当前实例
    private static final rpcBootstrap rpcBootstrap = new rpcBootstrap();

    //basic configs
    private String applicationName = "default";
    private ProtocolConfig protocolConfig;
    private int port = 8088;
    private Registry registry = new ZookeeperRegistry();

    //使用类做key 看是否重写了equal和toString
    public static final Map<InetSocketAddress, Channel> CHANNEL_CACHE = new HashMap<>();

    //维护已经发布且暴漏的服务列表 key -> interface 权限命名 value -> serviceConfig
    private final static Map<String, ServiceConfig<?>> SERVICE_LIST = new HashMap<>();

    //定义全局被挂起的completableFuture
    public static Map<Long, CompletableFuture<Object>> PENDING_REQUEST = new ConcurrentHashMap<>(128);


    private rpcBootstrap(){

    }

    public static rpcBootstrap getInstance() {
        return rpcBootstrap;
    }

    //用来定义当前应用的名字
    public rpcBootstrap application(String applicationName){
        this.applicationName = applicationName;
        return this;
    }

    //配置注册中心
    public rpcBootstrap registry(RegistryConfig registryConfig) {
        this.registry = registryConfig.getRegistry();
        return this;
    }

    //配置当前暴漏服务使用的协议
    public rpcBootstrap protocol(ProtocolConfig protocolConfig) {
        this.protocolConfig = protocolConfig;
        return this;
    }
    //封装的需要发布的服务
    //将接口 实现注册到服务中心
    public rpcBootstrap publish(ServiceConfig<?> service) {
        registry.register(service);

        SERVICE_LIST.put(service.getInterface().getName(), service);
        //1. 服务调用方 通过接口 方法名 具体方法参数 列表发起调用 提供方怎么知道使用哪一个实现
        //new springbean factory.getclass() 自己维护映射关系
        return this;
    }

    //批量发布
    public rpcBootstrap publish(List<ServiceConfig<?>> service) {
        for (ServiceConfig<?> serviceConfig : service) {
            this.publish(serviceConfig);
        }
        return this;
    }

    //start netty service
    public void start(){
        //boss only responsible for handle the requests and dispatch the these to worker
        NioEventLoopGroup bosses = new NioEventLoopGroup(2);
        NioEventLoopGroup workers = new NioEventLoopGroup(10);

        try {
            //need a server guide the program
            ServerBootstrap serverBootstrap = new ServerBootstrap();
            serverBootstrap
                    .group(bosses, workers)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel socketChannel) throws Exception {
                            socketChannel.pipeline().addLast(new SimpleChannelInboundHandler<>() {
                                @Override
                                protected void channelRead0(ChannelHandlerContext channelHandlerContext, Object msg) throws Exception {
                                    ByteBuf byteBuf = (ByteBuf) msg;
                                    log.info("msg -> {}", byteBuf.toString(Charset.defaultCharset()));
                                    channelHandlerContext.channel().writeAndFlush(Unpooled.copiedBuffer("rpc-hello".getBytes(StandardCharsets.UTF_8)));
                                }
                            });
                        }
                    });
            //bind a port
            ChannelFuture future = serverBootstrap.bind(port).sync();

            System.out.println("Netty server started on port " + port);

            future.channel().closeFuture().sync();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            bosses.shutdownGracefully();
            workers.shutdownGracefully();
        }

    }

    //服务调用方的相关api
    //拿到相关配置项-注册中心
    //配置reference 调用get方法时 方便生成代理对象
    public void reference(ReferenceConfig<?> reference) {
        reference.setRegistry(registry);
    }
}
