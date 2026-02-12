package com.Liam.serialize;

import com.Liam.serialize.Impl.JdkSerializer;
import com.Liam.serialize.Impl.hessianSerializer;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @author: Liam
 * @date: 2026-02-11 17:57
 * @desc:
 */
@Slf4j
public class serializerFactory {

    private final static ConcurrentHashMap<String, serializeWrapper> SERIALISETYPE_CACHE = new ConcurrentHashMap<>(8);

    private final static ConcurrentHashMap<Byte, serializeWrapper> SERIALISETYPE_CACHE_CODE = new ConcurrentHashMap<>(8);


    static {
        serializeWrapper jdk = new serializeWrapper((byte) 1, "jdk", new JdkSerializer());

        serializeWrapper hessian = new serializeWrapper((byte) 2, "hessian", new hessianSerializer());

        SERIALISETYPE_CACHE.put("jdk", jdk);

        SERIALISETYPE_CACHE.put("hessian", hessian);

        serializeWrapper jkdSerial = SERIALISETYPE_CACHE_CODE.put((byte) 1, jdk);

        serializeWrapper hessianWrapper = SERIALISETYPE_CACHE_CODE.put((byte) 2, hessian);

    }

    //使用工厂方法获取serialiseWrapper
    public static serializeWrapper getSerialise(String serialiseType) {
        serializeWrapper serializeWrapper = SERIALISETYPE_CACHE.get(serialiseType);
        if (serialiseType == null) {
            log.error("未发现可用的serializer，使用默认jdk进行serialise");
            return SERIALISETYPE_CACHE.get("jdk");
        }
        return serializeWrapper;
    }


    public static serializeWrapper getSerialise(Byte serialiseCode) {
        serializeWrapper serializeWrapper = SERIALISETYPE_CACHE_CODE.get(serialiseCode);
        if (serialiseCode == null) {
            log.error("未发现可用的serializer，使用默认jdk进行serialise");
            return SERIALISETYPE_CACHE_CODE.get("jdk");
        }
        return serializeWrapper;
    }
}
