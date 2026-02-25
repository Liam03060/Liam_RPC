package com.Liam.transport.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: Liam
 * @date: 2026-02-06 14:01
 * @desc: 服务调用方 发送的请求内容
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RpcRequest {

    private Long requestId;

    private byte requestType;

    private byte compressType;

    private byte serialiseType;

    private Long timeStamp;

    private RequestPayload requestPayload;


}
