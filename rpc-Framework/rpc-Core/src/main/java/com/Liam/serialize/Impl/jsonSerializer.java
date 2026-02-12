package com.Liam.serialize.Impl;

import com.Liam.serialize.Serializer;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;

/**
 * @author: Liam
 * @date: 2026-02-12 15:45
 * @desc:
 */
@Slf4j
public class jsonSerializer implements Serializer {
    @Override
    public byte[] serialize(Object object) {
        if (object == null){
            return null;
        }
            byte[] jsonBytes = JSON.toJSONBytes(object);
        if (log.isDebugEnabled()){
            log.debug("对象【{}】已经完成了序列化操作，操作结果字节数为【{}】",object, jsonBytes.length);
        }
        return jsonBytes;
    }

    @Override
    public <T> T deserialize(byte[] bytes, Class<T> clazz) {
        if (bytes == null || clazz == null){
            return null;
        }
        T t = JSON.parseObject(bytes, clazz);
        if (log.isDebugEnabled()){
            log.debug("对象【{}】已经完成了反序列化操作", clazz);
        }
        return t;
    }
}
