package com.Liam.transport.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: Liam
 * @date: 2026-02-08 16:58
 * @desc: 服务提供方 返回的内容
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RpcResponse {

    private Long responseId;

    private byte compressType;

    private byte serialiseType;

    //1: successful 2. failure
    private byte responseCode;

    private Object responseLoad;

    private Long timeStamp;

}
