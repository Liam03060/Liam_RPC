package com.Liam.transport.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author: Liam
 * @date: 2026-02-06 14:04
 * @desc:描述请求方法
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestPayload implements Serializable {
    //com.Liam.helloRpc
    private String interfaceName;

    //sayHi
    private String methodName;

    //参数分为参数类型 具体参数
    private Class<?>[] parameterType;

    //具体参数
    private Object[] parameterValue;

    //返回值封装
    private Class<?> returnType;


}
