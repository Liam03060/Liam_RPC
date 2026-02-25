package com.Liam.channelHandler.handler;

import com.Liam.ServiceConfig;
import com.Liam.rpcBootstrap;
import com.Liam.rpcEnum.RpcResponseCode;
import com.Liam.rpcEnum.requestType;
import com.Liam.transport.message.RequestPayload;
import com.Liam.transport.message.RpcRequest;
import com.Liam.transport.message.RpcResponse;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @author: Liam
 * @date: 2026-02-07 14:35
 * @desc: Receive the decoded rpcRequest and invoke correspondent service method and return the result to the client
 */

@Slf4j
public class MethodCallHandler extends SimpleChannelInboundHandler<RpcRequest> {
    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, RpcRequest rpcRequest) throws Exception {
        //获得 rpcRequest
        RequestPayload requestPayload = rpcRequest.getRequestPayload();

        log.info("ANSWER_TIME_CHANNEL_CACHE", requestPayload);

        System.out.println("已经获取到 requestPayload" + requestPayload);

        Object result = null;
        if (!(rpcRequest.getRequestType() == requestType.HEART_BEAT.getId())){
            //根据负载内容进行方法调用
            result = callTargetMethod(requestPayload);
            if (log.isDebugEnabled()){
                log.debug("请求[{}]已经在服务端完成方法调用", rpcRequest.getRequestId());
            }
        }

        //封装响应
        RpcResponse rpcResponse = new RpcResponse();
        rpcResponse.setResponseCode(RpcResponseCode.SUCCESS.getCode());
        rpcResponse.setResponseId(rpcRequest.getRequestId());
        rpcResponse.setCompressType(rpcRequest.getCompressType());
        rpcResponse.setSerialiseType(rpcRequest.getSerialiseType());
        rpcResponse.setResponseLoad(result);

        log.info("服务端Response封装完毕：", rpcResponse);
        System.out.println("Response为:" + rpcResponse);

        //写出响应
        channelHandlerContext.channel().writeAndFlush(rpcResponse);
    }

    private Object callTargetMethod(RequestPayload requestPayload) {
        String methodName = requestPayload.getMethodName();
        String interfaceName = requestPayload.getInterfaceName();
        Class<?>[] parameterType = requestPayload.getParameterType();
        Object[] parameterValue = requestPayload.getParameterValue();

        //寻找合适的类完成方法调用
        ServiceConfig<?> serviceConfig = rpcBootstrap.SERVICE_LIST.get(interfaceName);

        Object ref = serviceConfig.getRef();

        //通过反射调用
        //1. 获取方法对象 2.执行invoke方法
        Object returnValue;
        try {
            Class<?> aClass = ref.getClass();
            Method method = aClass.getMethod(methodName, parameterType);
            returnValue = method.invoke(ref, parameterValue);
        } catch (InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {
            log.error("Occur an exception when invoke request {[]}  method{[]}" ,interfaceName, methodName);
            throw new RuntimeException(e);
        }
        return returnValue;
    }
}

