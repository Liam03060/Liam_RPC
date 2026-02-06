package com.Liam;

import com.Liam.channelHandler.MyConsumerInitializer;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import lombok.extern.slf4j.Slf4j;

/**
 * @author: Liam
 * @date: 2026-02-05 12:59
 * @desc:
 */

//Provide a bootstrap instance
@Slf4j
public class nettyBootStrapInitializer {
    private final static Bootstrap bootstrap = new Bootstrap();

    static {
        NioEventLoopGroup group = new NioEventLoopGroup();
        //缓存channel 缓存中没有 再去创建channel
         bootstrap.group(group)
                .channel(NioSocketChannel.class)
                .handler(new MyConsumerInitializer());
    }

    private nettyBootStrapInitializer(){

    }

    public static Bootstrap getBootstrap() {
        return bootstrap;
    }
}
