package com.Liam.channelHandler.handler;

import com.Liam.transport.message.MessageConstant;
import com.Liam.transport.message.RpcResponse;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

@Slf4j
public class RpcResponseMessageEncoder extends MessageToByteEncoder<RpcResponse> {

    @Override
    protected void encode(ChannelHandlerContext ctx, RpcResponse rpcResponse, ByteBuf byteBuf) throws Exception {
        byte[] body = getBodyBytes(rpcResponse.getResponseLoad());

        // 写 header
        byteBuf.writeBytes(MessageConstant.MAGIC);        // 4
        byteBuf.writeByte(MessageConstant.VERSION);      // 1
        byteBuf.writeShort(MessageConstant.HEADER_LENGTH); // 2

        // 占位 fullLength
        int fullLengthIndex = byteBuf.writerIndex();
        byteBuf.writeInt(0); // 4

        // 写响应元信息
        byteBuf.writeByte(rpcResponse.getResponseCode());  // 1
        byteBuf.writeByte(rpcResponse.getSerialiseType());// 1
        byteBuf.writeByte(rpcResponse.getCompressType()); // 1
        byteBuf.writeLong(rpcResponse.getResponseId());   // 8

        // 写 body
        if (body != null && body.length > 0) {
            byteBuf.writeBytes(body);
        }

        // 回填 fullLength
        int fullLength = byteBuf.writerIndex() - fullLengthIndex - 4; // 去掉占位本身
        byteBuf.setInt(fullLengthIndex, fullLength);
    }

    private byte[] getBodyBytes(Object responseBody) {
        if (responseBody == null) return null;

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(responseBody);
            oos.flush();
            return bos.toByteArray();
        } catch (IOException e) {
            log.error("Serialization failure", e);
            throw new RuntimeException(e);
        }
    }
}
