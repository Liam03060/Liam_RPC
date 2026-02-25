package com.Liam.channelHandler.handler;

import com.Liam.compress.Compressor;
import com.Liam.compress.compressorFactory;
import com.Liam.serialize.Serializer;
import com.Liam.serialize.serializerFactory;
import com.Liam.transport.message.MessageConstant;
import com.Liam.transport.message.RpcResponse;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Date;

@Slf4j
public class RpcResponseMessageEncoder extends MessageToByteEncoder<RpcResponse> {

    @Override
    protected void encode(ChannelHandlerContext ctx, RpcResponse rpcResponse, ByteBuf byteBuf) throws Exception {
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
        byteBuf.writeLong(new Date().getTime());          //8

        byte[] body = null;
        if (rpcResponse.getResponseLoad() != null){
            //对响应做序列化
            Serializer serializer = serializerFactory
                    .getSerialiseByCode(rpcResponse.getSerialiseType()).getSerializer();

            body = serializer.serialize(rpcResponse.getResponseLoad());

            if (log.isDebugEnabled()){
                log.debug("provider response 序列化成功 内容为："+ Arrays.toString(body));
            }

            //对响应做压缩
            Compressor compressor = compressorFactory.getCompressorByCode(rpcResponse.getCompressType()).getCompressor();
            body = compressor.compress(body);

            if (log.isDebugEnabled()){
                log.debug("provider response 压缩成功 内容为："+ Arrays.toString(body));
            }
        }

        // 写 body
        if (body != null && body.length > 0) {
            byteBuf.writeBytes(body);
        }
        // 回填 fullLength
        int fullLength = byteBuf.writerIndex();
        byteBuf.setInt(fullLengthIndex, fullLength);
        log.info("给【{}】回复内容为【{}】", rpcResponse.getResponseId(), rpcResponse);
    }
}
