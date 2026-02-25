package com.Liam.channelHandler.handler;

import com.Liam.compress.Compressor;
import com.Liam.compress.compressorFactory;
import com.Liam.serialize.Serializer;
import com.Liam.serialize.serializerFactory;
import com.Liam.transport.message.MessageConstant;
import com.Liam.transport.message.RpcResponse;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Date;

@Slf4j
public class RpcResponseMessageDecoder extends LengthFieldBasedFrameDecoder {

    public RpcResponseMessageDecoder() {
        super(
                MessageConstant.MAX_FRAME_LENGTH,
                MessageConstant.MAGIC.length + MessageConstant.VERSION_LENGTH + MessageConstant.HEADER_FIELD_LENGTH, // 7
                MessageConstant.FULL_FIELD_LENGTH, // 4
                -(MessageConstant.MAGIC.length + MessageConstant.VERSION_LENGTH + MessageConstant.HEADER_FIELD_LENGTH + MessageConstant.FULL_FIELD_LENGTH), // -11
                0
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
        long timeStamp = frame.readLong();

        RpcResponse response = new RpcResponse();
        response.setResponseCode(responseCode);
        response.setSerialiseType(serialiseType);
        response.setCompressType(compressType);
        response.setResponseId(responseId);
        response.setTimeStamp(timeStamp);

        int bodyLength = fullLength - headerLen;
        if (bodyLength > 0) {
            byte[] body = new byte[bodyLength];
            frame.readBytes(body);

            //先解压缩
            Compressor compressor = compressorFactory.getCompressorByCode(response.getCompressType()).getCompressor();
            body = compressor.deCompress(body);

            if (log.isDebugEnabled()) {
                log.info("Consumer 压缩response成功 内容为" + Arrays.toString(body));
            }

            //反序列化
            Serializer serializer = serializerFactory.getSerialiseByCode(response.getSerialiseType()).getSerializer();

            Object deserializeBody = serializer.deserialize(body, Object.class);

            response.setResponseLoad(deserializeBody);

            if (log.isDebugEnabled()) {
                log.info("Consumer 反序列化response成功 内容为" + deserializeBody);
            }
        }
        log.debug("解码成功, ResponseID = {}", responseId);
        return response;
    }
}