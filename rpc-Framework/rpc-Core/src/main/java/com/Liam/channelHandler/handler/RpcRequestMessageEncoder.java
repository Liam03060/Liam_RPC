package com.Liam.channelHandler.handler;

import com.Liam.rpcEnum.requestType;
import com.Liam.transport.message.RequestPayload;
import com.Liam.transport.message.RpcRequest;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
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
public class RpcRequestMessageEncoder extends MessageToByteEncoder<RpcRequest> {
    @Override
    protected void encode(ChannelHandlerContext ctx, RpcRequest rpcRequest, ByteBuf byteBuf) throws Exception {
        byte[] body = getBodyBytes(rpcRequest.getRequestPayload());

        // 1. 写 MAGIC
        byteBuf.writeBytes(MessageConstant.MAGIC); // 4
        byteBuf.writeByte(MessageConstant.VERSION); // 1
        byteBuf.writeShort(MessageConstant.HEADER_LENGTH); // 2

        // 2. 占位 FULL_LENGTH
        int fullLengthIndex = byteBuf.writerIndex();
        byteBuf.writeInt(0); // 4 字节占位

        // 3. 写类型 + requestId
        byteBuf.writeByte(rpcRequest.getRequestType());
        byteBuf.writeByte(rpcRequest.getSerialiseType());
        byteBuf.writeByte(rpcRequest.getCompressType());
        byteBuf.writeLong(rpcRequest.getRequestId());

        // 4. 写 body
        if (body != null && body.length > 0) {
            byteBuf.writeBytes(body);
        }

        // 5. 回填 FULL_LENGTH
        int fullLength = MessageConstant.HEADER_LENGTH + (body == null ? 0 : body.length);
        byteBuf.setInt(fullLengthIndex, fullLength);

        log.info("ByteBuf是: {}", ByteBufUtil.hexDump(byteBuf));
    }

    private byte[] getBodyBytes(RequestPayload requestPayload) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(requestPayload);
            oos.flush();
            return bos.toByteArray();
        } catch (IOException e) {
            log.error("serialization failure", e);
            throw new RuntimeException(e);
        }
    }
}


