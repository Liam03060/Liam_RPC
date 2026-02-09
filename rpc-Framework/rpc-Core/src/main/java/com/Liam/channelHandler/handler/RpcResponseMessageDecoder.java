package com.Liam.channelHandler.handler;

import com.Liam.transport.message.MessageConstant;
import com.Liam.transport.message.RpcResponse;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;

@Slf4j
public class RpcResponseMessageDecoder extends LengthFieldBasedFrameDecoder {

    public RpcResponseMessageDecoder() {
        super(
                MessageConstant.MAX_FRAME_LENGTH,
                MessageConstant.MAGIC.length + MessageConstant.VERSION_LENGTH, // length field offset
                MessageConstant.FULL_FIELD_LENGTH, // length field length
                0, // lengthAdjustment
                0  // initialBytesToStrip
        );
    }

    @Override
    protected Object decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        ByteBuf frame = (ByteBuf) super.decode(ctx, in);
        if (frame == null) return null;

        // 校验 magic
        byte[] magic = new byte[MessageConstant.MAGIC.length];
        frame.readBytes(magic);
        for (int i = 0; i < magic.length; i++) {
            if (magic[i] != MessageConstant.MAGIC[i]) {
                throw new RuntimeException("Magic mismatch");
            }
        }

        byte version = frame.readByte();
        if (version > MessageConstant.VERSION) {
            throw new RuntimeException("Unsupported version");
        }

        short headerLen = frame.readShort();
        int fullLength = frame.readInt();

        byte responseCode = frame.readByte();
        byte serialiseType = frame.readByte();
        byte compressType = frame.readByte();
        long responseId = frame.readLong();

        RpcResponse response = new RpcResponse();
        response.setResponseCode(responseCode);
        response.setSerialiseType(serialiseType);
        response.setCompressType(compressType);
        response.setResponseId(responseId);

        int bodyLength = fullLength - headerLen;
        if (bodyLength > 0) {
            byte[] body = new byte[bodyLength];
            frame.readBytes(body);
            try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(body))) {
                Object payload = ois.readObject();
                response.setResponseLoad(payload);
            } catch (ClassNotFoundException | IOException e) {
                log.error("Deserialize RpcResponse failure, responseId = {}", responseId, e);
                throw new RuntimeException(e);
            }
        }

        if (log.isDebugEnabled()) {
            log.debug("Decode RpcResponse success, responseId = {}", responseId);
        }

        return response;
    }
}