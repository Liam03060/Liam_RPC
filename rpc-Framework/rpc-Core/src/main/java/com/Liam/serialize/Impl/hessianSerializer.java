package com.Liam.serialize.Impl;

import com.Liam.serialize.Serializer;
import com.caucho.hessian.io.Hessian2Input;
import com.caucho.hessian.io.Hessian2Output;
import lombok.extern.slf4j.Slf4j;

import java.io.*;

/**
 * @author: Liam
 * @date: 2026-02-11 17:20
 * @desc:
 */

@Slf4j
public class hessianSerializer implements Serializer {
    @Override
    public byte[] serialize(Object object) {
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();) {
            Hessian2Output hessian2Output = new Hessian2Output(byteArrayOutputStream);
            hessian2Output.writeObject(object);

            hessian2Output.flush();
            if (log.isDebugEnabled()) {
                log.debug("对象使用hessian进行了序列化");
            }
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public <T> T deserialize(byte[] bytes, Class<T> clazz) {
        if (bytes == null || clazz == null) {
            return null;
        }

        try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);) {
            Hessian2Input hessian2Input = new Hessian2Input(byteArrayInputStream);
            Object object = hessian2Input.readObject();
            hessian2Input.close();
            return clazz.cast(object);
        } catch (IOException e) {
            log.error("Hessian反序列化出现问题, clazz={}", clazz, e);
            throw new RuntimeException(e);
        }
    }

}