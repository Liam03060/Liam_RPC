package com.Liam.channelHandler;

import com.Liam.channelHandler.handler.*;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;

/**
 * @author: Liam
 * @date: 2026-02-06 13:45
 * @desc:
 */
public class MyConsumerInitializer extends ChannelInitializer<SocketChannel> {

    @Override
    protected void initChannel(SocketChannel socketChannel) throws Exception {
        socketChannel.pipeline()
                //netty日志处理器
                .addLast(new LoggingHandler(LogLevel.DEBUG))
                //消息编码器
                .addLast(new RpcRequestMessageEncoder())
                //入栈消息解码器
                .addLast(new RpcResponseMessageDecoder())
                //处理结果
                .addLast(new MySimpleChannelInboundHandler());
    }
}
