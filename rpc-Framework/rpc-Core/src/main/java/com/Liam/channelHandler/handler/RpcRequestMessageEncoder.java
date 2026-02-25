package com.Liam.channelHandler.handler;

import com.Liam.compress.Compressor;
import com.Liam.compress.compressorFactory;
import com.Liam.serialize.serializerFactory;
import com.Liam.serialize.Serializer;
import com.Liam.transport.message.RpcRequest;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import com.Liam.transport.message.MessageConstant;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Date;

/**
 * @author: Liam
 * @date: 2026-02-06 14:39
 * @desc:出栈时经过的第一个处理器
 */
@Slf4j
public class RpcRequestMessageEncoder extends MessageToByteEncoder<RpcRequest> {
    @Override
    protected void encode(ChannelHandlerContext ctx, RpcRequest rpcRequest, ByteBuf byteBuf) throws Exception {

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
        byteBuf.writeLong(new Date().getTime());

        //根据配置序列化方式进行序列化
        Serializer serialise = serializerFactory.getSerialiseByCode(rpcRequest.getSerialiseType()).getSerializer();

        //序列化结束
        byte[] body = serialise.serialize(rpcRequest.getRequestPayload());

        if (log.isDebugEnabled()){
            log.debug("consumer 序列化成功，结果为：" + Arrays.toString(body));
        }

        if (body != null && body.length != 0){
            //根据配置的压缩方式进行压缩
            Compressor compressor = compressorFactory.getCompressorByCode(rpcRequest.getCompressType()).getCompressor();
            body = compressor.compress(body);

            if (log.isDebugEnabled()){
                log.debug("consumer 压缩成功，结果为：" + Arrays.toString(body));
            }
        }

        // 4. 写 body
        if (body != null && body.length > 0) {
            byteBuf.writeBytes(body);
        }

        // 5. 回填 FULL_LENGTH
        int fullLength = MessageConstant.HEADER_LENGTH + (body == null ? 0 : body.length);
        byteBuf.setInt(fullLengthIndex, fullLength);

        log.info("ByteBuf是: {}", ByteBufUtil.hexDump(byteBuf));
    }

}


