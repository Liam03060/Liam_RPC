package com.Liam.channelHandler.handler;

import com.Liam.ServiceConfig;
import com.Liam.rpcBootstrap;
import com.Liam.transport.message.RequestPayload;
import com.Liam.transport.message.RpcRequest;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @author: Liam
 * @date: 2026-02-07 14:35
 * @desc:
 */
public class MethodCallHandler extends SimpleChannelInboundHandler<RpcRequest> {
    private static final Logger log = LoggerFactory.getLogger(MethodCallHandler.class);

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, RpcRequest rpcRequest) throws Exception {
        //获得 rpcRequest
        RequestPayload requestPayload = rpcRequest.getRequestPayload();

        //根据负载内容进行方法调用
         Object object = callTargetMethod(requestPayload);

         //封装响应

        //写出响应
        channelHandlerContext.channel().writeAndFlush(object);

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
        Object returnValue = null;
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
