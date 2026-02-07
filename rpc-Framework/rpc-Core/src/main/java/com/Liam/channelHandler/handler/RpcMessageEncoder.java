package com.Liam.channelHandler.handler;

import com.Liam.rpcEnum.requestType;
import com.Liam.transport.message.RequestPayload;
import com.Liam.transport.message.RpcRequest;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import com.Liam.transport.message.MessageConstant;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

/**
 * @author: Liam
 * @date: 2026-02-06 14:39
 * @desc:出栈时经过的第一个处理器
 */
@Slf4j
public class RpcMessageEncoder extends MessageToByteEncoder<RpcRequest> {
    @Override
    protected void encode(ChannelHandlerContext channelHandlerContext, RpcRequest rpcRequest, ByteBuf byteBuf) throws Exception {
        byte[] body = getbodyBytes(rpcRequest.getRequestPayload());

        byteBuf.writeBytes(MessageConstant.MAGIC)
                .writeByte(MessageConstant.VERSION)
                .writeShort(MessageConstant.HEADER_LEN)
                //报文总长度
                .writerIndex(byteBuf.writerIndex() + MessageConstant.HEAD_FIELD_LENGTH)
                .writeByte(rpcRequest.getCompressType())
                .writeByte(rpcRequest.getRequestType())
                .writeByte(rpcRequest.getSerialiseType())
                .writeLong(rpcRequest.getRequestId());
                //把body写入请求体
        //如果是心跳请求 就不处理请求体
        if (rpcRequest.getRequestType() == requestType.HEART_BEAT.getId()){
           //独立处理总长度
            int index = byteBuf.writerIndex();
            byteBuf.writerIndex(MessageConstant.MAGIC.length + MessageConstant.VERSION + MessageConstant.HEAD_FIELD_LENGTH);

            byteBuf.writerIndex(MessageConstant.HEADER_LEN);

            byteBuf.writerIndex(index);
            return;
        }

        //写入请求体
        byteBuf.writeBytes(body);
        int index = byteBuf.writerIndex();

        byteBuf.writerIndex(MessageConstant.MAGIC.length + MessageConstant.VERSION + MessageConstant.HEAD_FIELD_LENGTH);

                byteBuf.writerIndex(MessageConstant.HEADER_LEN + body.length);

                byteBuf.writerIndex(index);

        //将写指针位置移动到总长度位置上
    }

    private byte[] getbodyBytes(RequestPayload requestPayload) {
        //对象如何变成一个字节数组
        //序列化
        //定义一个 ByteArrayOutputStream
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ObjectOutputStream outputStream = new ObjectOutputStream(byteArrayOutputStream);
            outputStream.writeObject(requestPayload);
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            log.error("serialization failure");
            throw new RuntimeException(e);
        }

        //压缩

    }
}
