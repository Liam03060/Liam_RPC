package com.Liam.channelHandler.handler;

import com.Liam.compress.Compressor;
import com.Liam.compress.compressorFactory;
import com.Liam.serialize.Serializer;
import com.Liam.serialize.serializerFactory;
import com.Liam.transport.message.MessageConstant;
import com.Liam.transport.message.RequestPayload;
import com.Liam.transport.message.RpcRequest;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;

/**
 * @author: Liam
 * @date: 2026-02-07 13:03
 * @desc: Decode the received ByteBuf to rpcRequest object
 */
@Slf4j
public class RpcRequestMessageDecoder extends LengthFieldBasedFrameDecoder {

    public RpcRequestMessageDecoder() {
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
        System.out.println("decode called, readableBytes=" + in.readableBytes());
        ByteBuf frame = (ByteBuf) super.decode(ctx, in);
        if (frame == null) {
            log.warn("Frame not ready yet, readableBytes={}", in.readableBytes());
            return null;
        }
        return decodeFrame(frame);
    }

    private RpcRequest decodeFrame(ByteBuf byteBuf) {
        byte[] magic = new byte[MessageConstant.MAGIC.length];
        byteBuf.readBytes(magic);
        for (int i = 0; i < magic.length; i++) {
            if (magic[i] != MessageConstant.MAGIC[i]) {
                throw new RuntimeException("Magic mismatch");
            }
        }

        byte version = byteBuf.readByte();
        if (version > MessageConstant.VERSION) {
            throw new RuntimeException("Unsupported version: " + version);
        }

        short headLength = byteBuf.readShort();
        int fullLength = byteBuf.readInt();

        byte requestTypeId = byteBuf.readByte();
        byte serialiseType = byteBuf.readByte();
        byte compressType = byteBuf.readByte();
        long requestId = byteBuf.readLong();

        RpcRequest rpcRequest = new RpcRequest();
        rpcRequest.setRequestType(requestTypeId);
        rpcRequest.setSerialiseType(serialiseType);
        rpcRequest.setCompressType(compressType);
        rpcRequest.setRequestId(requestId);

        int payloadLength = fullLength - headLength;
        if (payloadLength > 0) {
            byte[] payloadBytes = new byte[payloadLength];
            byteBuf.readBytes(payloadBytes);

            //先解压缩
            Compressor compressor = compressorFactory.getCompressorByCode(compressType).getCompressor();
            payloadBytes = compressor.deCompress(payloadBytes);

            if (log.isDebugEnabled()){
                log.debug("Provider 解压缩成功 结果为：" + Arrays.toString(payloadBytes));
            }

            //反序列化
            Serializer serializer = serializerFactory.getSerialise(serialiseType).getSerializer();
            RequestPayload deserialize = serializer.deserialize(payloadBytes, RequestPayload.class);

            if (log.isDebugEnabled()){
                log.debug("Provider 反序列化成功 结果为：" + deserialize);
            }
            rpcRequest.setRequestPayload(deserialize);
        }

        log.info("Decode success, rpcRequest = {}", rpcRequest);
        return rpcRequest;
    }
}


