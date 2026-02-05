package com.Liam;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.Charset;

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
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel socketChannel) throws Exception {
                        socketChannel.pipeline().addLast(new SimpleChannelInboundHandler<ByteBuf>() {
                            @Override
                            protected void channelRead0(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf) throws Exception {
                                log.info("byteBuf -> {}", byteBuf.toString(Charset.defaultCharset()));
                            }
                        });
                    }
                });
    }

    private nettyBootStrapInitializer(){

    }

    public static Bootstrap getBootstrap() {
        return bootstrap;
    }
}
