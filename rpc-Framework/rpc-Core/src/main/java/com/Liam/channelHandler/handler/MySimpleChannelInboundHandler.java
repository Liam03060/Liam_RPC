package com.Liam.channelHandler.handler;

import com.Liam.rpcBootstrap;
import com.Liam.transport.message.RpcResponse;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.Charset;
import java.util.concurrent.CompletableFuture;

/**
 * @author: Liam
 * @date: 2026-02-06 13:39
 * @desc:
 */
@Slf4j
public class MySimpleChannelInboundHandler extends SimpleChannelInboundHandler<RpcResponse> {
    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, RpcResponse rpcResponse) throws Exception {
        //服务提供方给予的结果
        Object responseLoad = rpcResponse.getResponseLoad();
        //从全局的挂起请求中寻找与之匹配待处理的completableFuture
        CompletableFuture<Object> completableFuture = rpcBootstrap.PENDING_REQUEST.get(1L);

        completableFuture.complete(responseLoad);

        if (log.isDebugEnabled()){
            log.info("Find the [{}] completableFuture handle the response results", rpcResponse.getResponseId());
        }
    }
}
