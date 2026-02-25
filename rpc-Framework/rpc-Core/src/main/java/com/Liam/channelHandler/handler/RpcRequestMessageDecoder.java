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
// | 魔术值 | 版本 | 头长度 | 总长度 | 请求类型 | 序列化 | 压缩 | 请求ID | Payload |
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
        //判断魔术值是否匹配 确认这是“我们的协议”
        byte[] magic = new byte[MessageConstant.MAGIC.length];
        byteBuf.readBytes(magic);
        for (int i = 0; i < magic.length; i++) {
            if (magic[i] != MessageConstant.MAGIC[i]) {
                throw new RuntimeException("Magic mismatch");
            }
        }

        //判断版本是否匹配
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
        long timeStamp = byteBuf.readLong();

        RpcRequest rpcRequest = new RpcRequest();
        rpcRequest.setRequestType(requestTypeId);
        rpcRequest.setSerialiseType(serialiseType);
        rpcRequest.setCompressType(compressType);
        rpcRequest.setRequestId(requestId);
        rpcRequest.setTimeStamp(timeStamp);

        //接收 → 解压 → 反序列化
        int payloadLength = fullLength - headLength;
        //查看是否有内容
        if (payloadLength > 0) {
            byte[] payloadBytes = new byte[payloadLength];
            byteBuf.readBytes(payloadBytes);

            //先解压缩，工厂设计模式 一个线程安全的压缩器注册工厂，根据名称或编号返回对应实现
            Compressor compressor = compressorFactory.getCompressorByCode(compressType).getCompressor();
            payloadBytes = compressor.deCompress(payloadBytes);

            if (log.isDebugEnabled()){
                log.debug("Provider 解压缩成功，结果为：" + Arrays.toString(payloadBytes));
            }

            //反序列化
            Serializer serializer = serializerFactory.getSerialiseByCode(serialiseType).getSerializer();
            RequestPayload deserialize = serializer.deserialize(payloadBytes, RequestPayload.class);

            if (log.isDebugEnabled()){
                log.debug("Provider 反序列化成功，结果为：" + deserialize);
            }
            rpcRequest.setRequestPayload(deserialize);
        }

        log.info("Decode success, rpcRequest = {}", rpcRequest);
        return rpcRequest;
    }
}


