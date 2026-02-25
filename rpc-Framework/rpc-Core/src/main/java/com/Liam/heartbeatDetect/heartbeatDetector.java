package com.Liam.heartbeatDetect;

import com.Liam.compress.compressorFactory;
import com.Liam.discovery.Registry;
import com.Liam.nettyBootStrapInitializer;
import com.Liam.rpcBootstrap;
import com.Liam.rpcEnum.requestType;
import com.Liam.serialize.serializerFactory;
import com.Liam.transport.message.RpcRequest;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static com.Liam.rpcBootstrap.ANSWER_TIME_CHANNEL_CACHE;

/**
 * @author: Liam
 * @date: 2026-02-25 15:42
 * @desc: 心跳检测器
 */
@Slf4j
public class heartbeatDetector {

    public static void heartbeatDetector(String ServiceName){

        //进行心跳检测时 首先把响应时长清空
        ANSWER_TIME_CHANNEL_CACHE.clear();

        //从注册中心拉取服务列表并且建立连接
        Registry registry = rpcBootstrap.getInstance().getRegistry();

        List<InetSocketAddress> serviceList = registry.lookup(ServiceName);

        for (InetSocketAddress address : serviceList){
            try {
                if (!rpcBootstrap.CHANNEL_CACHE.containsKey(address)){
                    Channel channel = nettyBootStrapInitializer.getBootstrap()
                    //异步连接server
                    .connect(address).sync().channel();
                    //将连接进行缓存
                    rpcBootstrap.CHANNEL_CACHE.put(address, channel);
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        //任务 定期发送消息
        Thread thread = new Thread(() ->
            new Timer().scheduleAtFixedRate(new MyTimerTask(), 2000, 2000), "heartbeatDetectorThread");
        thread.setDaemon(true);
        thread.start();
    }

    private static class MyTimerTask extends TimerTask{
        @Override
        public void run() {
            //遍历所有channel
            Map<InetSocketAddress, Channel> channelCache = rpcBootstrap.CHANNEL_CACHE;

            //遍历map
            for (Map.Entry<InetSocketAddress, Channel> entry : channelCache.entrySet()){
                long start = System.currentTimeMillis();

                Channel channel = entry.getValue();

                //构建一个心跳请求
                RpcRequest heartBeatRpcRequest = RpcRequest.builder()
                        //requestId 唯一标识请求 用雪花算法进行生成
                        .requestId(rpcBootstrap.idGenerator.getId())
                        //压缩方式
                        .compressType(compressorFactory.getCompressorByType(rpcBootstrap.COMPRESS_TYPE).getCode())
                        //请求方式
                        .requestType(requestType.HEART_BEAT.getId())
                        //序列化方式
                        .serialiseType(serializerFactory.getSerialiseByType(rpcBootstrap.SERIALIZE_TYPE).getCode())
                        .timeStamp(start)
                        .build();

                CompletableFuture<Object> completableFuture = new CompletableFuture<>();
                //将CompletableFuture暴漏出去
                rpcBootstrap.PENDING_REQUEST.put(heartBeatRpcRequest.getRequestId(), completableFuture);

                channel.writeAndFlush(heartBeatRpcRequest).addListener((ChannelFutureListener) promise -> {
                    if (!promise.isSuccess()) {
                        completableFuture.completeExceptionally(promise.cause());
                    }
                });

                Long endTime;
                try {
                    completableFuture.get();
                    endTime = System.currentTimeMillis();
                } catch (InterruptedException | ExecutionException e) {
                    throw new RuntimeException(e);
                }

                Long time = endTime - start;

                log.debug("和[{}]服务器的响应时间是[{}]", entry.getKey(), time);

                ANSWER_TIME_CHANNEL_CACHE.put(time, channel);

                //ANSWER_TIME_CHANNEL_CACHE.firstEntry();

                channel.writeAndFlush(heartBeatRpcRequest);
            }
        }
    }
}
