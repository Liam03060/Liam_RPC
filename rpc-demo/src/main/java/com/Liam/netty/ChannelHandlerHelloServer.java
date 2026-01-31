package com.Liam.netty;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.nio.charset.StandardCharsets;

public class ChannelHandlerHelloServer extends ChannelInboundHandlerAdapter {
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        ByteBuf byteBuf = (ByteBuf) msg;
        System.out.println("Server has received the message: " + byteBuf.toString(StandardCharsets.UTF_8));

        ctx.writeAndFlush(
                Unpooled.copiedBuffer(
                        "hello Client".getBytes(StandardCharsets.UTF_8)
                )
        );
    }
}
