package com.Liam;

import com.Liam.discovery.Registry;
import com.Liam.discovery.RegistryConfig;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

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
     */
    public T get() {
        // 此处一定是使用动态代理完成了一些工作
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        Class<T>[] classes = new Class[]{interfaceRef};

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
                NioEventLoopGroup group = new NioEventLoopGroup();
                Bootstrap bootstrap = new Bootstrap();
                try {
                    bootstrap.group(group)
                            .channel(NioSocketChannel.class)
                            .remoteAddress(address)
                            .handler(new ChannelInitializer<SocketChannel>() {
                                @Override
                                protected void initChannel(SocketChannel socketChannel) throws Exception {
                                    socketChannel.pipeline().addLast(null);
                                }
                            });

                    //connect a server
                    ChannelFuture future = bootstrap.connect().sync();

                    future.channel()
                            .writeAndFlush(Unpooled.copiedBuffer("hello Server".getBytes(StandardCharsets.UTF_8)));

                    //block program and wait synchronize method
                    future.channel().closeFuture().sync();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } finally {
                    try {
                        group.shutdownGracefully().sync();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                //返回结果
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
