package com.Liam.channelHandler.handler;

import com.Liam.transport.message.MessageConstant;
import com.Liam.transport.message.RequestPayload;
import com.Liam.transport.message.RpcRequest;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import com.Liam.rpcEnum.requestType;

/**
 * @author: Liam
 * @date: 2026-02-07 13:03
 * @desc:
 */
@Slf4j
public class RpcMessageDecoder extends LengthFieldBasedFrameDecoder {
    public RpcMessageDecoder() {
        //最大帧长度 超过这个值会直接丢弃
        super(MessageConstant.MAX_FrameLength
                //长度字段偏移量
                , MessageConstant.MAGIC.length + MessageConstant.VERSION_LENGTH + MessageConstant.HEADER_LEN_LEN
                //长度字段的长度
                , MessageConstant.HEAD_FIELD_LENGTH
                //负载的适配长度
                , MessageConstant.MAGIC.length + MessageConstant.VERSION_LENGTH + MessageConstant.HEADER_LEN_LEN+ MessageConstant.HEAD_FIELD_LENGTH
                , 0);
    }

    @Override
    protected Object decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        Object decode = super.decode(ctx, in);
        if (decode instanceof ByteBuf byteBuf){
            return decodeFrame(byteBuf);

        }
        return null;
    }

    private Object decodeFrame(ByteBuf byteBuf) {
        byte[] magic = new byte[MessageConstant.MAGIC.length];
        //解析magic
        byteBuf.readBytes(magic);
        //检测magic是否匹配
        for (int i = 0; i < magic.length; i++){
            if (magic[i] != MessageConstant.MAGIC[i]){
                throw new RuntimeException("The magic not matches.");
            }
        }
        //解析版本号
        byte version = byteBuf.readByte();
        if(version > MessageConstant.VERSION){
            throw new RuntimeException("The current version is not support.");
        }
        //解析头部长度
        short headLength = byteBuf.readShort();

        //解析总长度
        int fullLength = byteBuf.readInt();

        //请求类型 序列化类型 压缩类型 请求ID

        byte requestType = byteBuf.readByte();

        byte serialiseType = byteBuf.readByte();

        byte compressType = byteBuf.readByte();

        long requestID = byteBuf.readLong();

        //封装
        RpcRequest rpcRequest = new RpcRequest();
        rpcRequest.setCompressType(compressType);
        rpcRequest.setSerialiseType(serialiseType);
        rpcRequest.setRequestType(requestType);

        //todo 心跳请求没有负载 此处可以判断并返回
        if (requestType == com.Liam.rpcEnum.requestType.HEART_BEAT.getId()){
            return rpcRequest;
        }

        //读取负载
        int payLoadLength = fullLength - headLength;
        byte[] payLoad = new byte[payLoadLength];
        byteBuf.readBytes(payLoad);

        //有字节数组后就可以
        //todo 解压缩 反序列化
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(payLoad);
        ObjectInputStream objectInputStream;
        try {
            objectInputStream = new ObjectInputStream(byteArrayInputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            RequestPayload requestPayload = (RequestPayload)objectInputStream.readObject();
            rpcRequest.setRequestPayload(requestPayload);
        } catch (IOException | ClassNotFoundException e) {
            log.error("Request [{}] occur an exception when deserializing", requestID, e);
        }
        log.info("Decode success, rpcRequest = {}", rpcRequest);

        return rpcRequest;

    }

}
