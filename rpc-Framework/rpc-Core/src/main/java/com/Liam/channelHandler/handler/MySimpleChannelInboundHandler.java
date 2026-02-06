package com.Liam.channelHandler.handler;

import com.Liam.rpcBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import java.nio.charset.Charset;
import java.util.concurrent.CompletableFuture;

/**
 * @author: Liam
 * @date: 2026-02-06 13:39
 * @desc:
 */
public class MySimpleChannelInboundHandler extends SimpleChannelInboundHandler<ByteBuf> {

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf) throws Exception {
        //服务提供方给予的结果
        String result = byteBuf.toString(Charset.defaultCharset());
        //从全局的挂起请求中寻找与之匹配待处理的completableFuture
        CompletableFuture<Object> completableFuture = rpcBootstrap.PENDING_REQUEST.get(1L);
        completableFuture.complete(result);
    }
}
