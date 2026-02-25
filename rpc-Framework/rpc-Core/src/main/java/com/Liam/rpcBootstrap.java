package com.Liam;

import com.Liam.channelHandler.handler.MethodCallHandler;
import com.Liam.channelHandler.handler.RpcResponseMessageEncoder;
import com.Liam.discovery.Registry;
import com.Liam.discovery.RegistryConfig;
import com.Liam.discovery.impl.ZookeeperRegistry;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import com.Liam.channelHandler.handler.RpcRequestMessageDecoder;
import com.Liam.heartbeatDetect.heartbeatDetector;
import com.Liam.loadBalancer.Impl.consistentHashBalancer;
import com.Liam.loadBalancer.LoadBalancer;
import com.Liam.transport.message.RpcRequest;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LoggingHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class rpcBootstrap {
    public static final int PORT = 8089;

    //服务提供方相关api
    //单例，希望每个应用程序只有一个实例
    //this 是当前实例
    private static final rpcBootstrap rpcBootstrap = new rpcBootstrap();
    public static LoadBalancer LOAD_BALANCER;

    public static final ThreadLocal<RpcRequest> REQUEST_THREAD_LOCAL = new ThreadLocal<>();

    //basic configs
    private String applicationName = "default";
    private ProtocolConfig protocolConfig;
    private Registry registry = new ZookeeperRegistry();

    public static final IdGenerator idGenerator = new IdGenerator(1, 1);

    public static String SERIALIZE_TYPE;

    public static String COMPRESS_TYPE;

    //使用类做key 看是否重写了equal和toString
    // InetSocketAddress encapsulate the IP port and address
    public static final Map<InetSocketAddress, Channel> CHANNEL_CACHE = new HashMap<>();

    //响应时长cache
    public static final TreeMap<Long, Channel> ANSWER_TIME_CHANNEL_CACHE = new TreeMap<>();

    //维护已经发布且暴漏的服务列表 key -> interface 权限命名 value -> serviceConfig
    public final static Map<String, ServiceConfig<?>> SERVICE_LIST = new HashMap<>();

    //定义全局被挂起的completableFuture
    public static Map<Long, CompletableFuture<Object>> PENDING_REQUEST = new ConcurrentHashMap<>(128);


    private rpcBootstrap(){}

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

    //封装需要发布的服务
    //将接口实现注册到服务中心
    public rpcBootstrap publish(ServiceConfig<?> service) {
        registry.register(service);
        //把服务暴漏到SERVICE_LIST上
        SERVICE_LIST.put(service.getInterface().getName(), service);
        //1. 服务调用方 通过接口 方法名 具体方法参数 列表发起调用 提供方怎么知道使用哪一个实现
        //new springBean factory.getClass() 自己维护映射关系
        log.info("服务[{}] 已经发布：", service.getInterface());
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
                            socketChannel.pipeline()
                                    //record the IO events and operation log
                                    .addLast(new LoggingHandler())
                                    .addLast(new RpcRequestMessageDecoder())
                                    .addLast(new MethodCallHandler())
                                    .addLast(new RpcResponseMessageEncoder());
                        }
                    });

            //bind a port
            ChannelFuture future = serverBootstrap.bind(PORT).sync();

            System.out.println("Netty server started on port " + PORT);

            future.channel().closeFuture().sync();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            bosses.shutdownGracefully();
            workers.shutdownGracefully();
        }
    }

    public rpcBootstrap serialise(String serialiseType){
        SERIALIZE_TYPE = serialiseType;
        if (log.isDebugEnabled()){
            log.debug("配置了序列化方式为："+serialiseType);
        }
        return rpcBootstrap;
    }

    public rpcBootstrap compress(String compressType){
        COMPRESS_TYPE = compressType;
        if (log.isDebugEnabled()){
            log.debug("配置了压缩方式为："+ compressType);
        }
        return rpcBootstrap;
    }

    //服务调用方的相关api
    //拿到相关配置项-注册中心
    //配置reference 调用get方法时 方便生成代理对象
    public rpcBootstrap reference(ReferenceConfig<?> reference) {
        reference.setRegistry(registry);
        rpcBootstrap.LOAD_BALANCER = new consistentHashBalancer();
        return this;
    }

    public Registry getRegistry() {
        return registry;
    }
}
