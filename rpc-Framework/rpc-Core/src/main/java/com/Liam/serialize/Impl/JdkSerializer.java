package com.Liam.serialize.Impl;

import com.Liam.exceptions.serializeException;
import com.Liam.serialize.Serializer;
import lombok.extern.slf4j.Slf4j;
import java.io.*;

/**
 * @author: Liam
 * @date: 2026-02-11 17:20
 * @desc:
 */

@Slf4j
public class JdkSerializer implements Serializer {
    @Override
    public byte[] serialize(Object object) {
        if (object == null) {
            throw new IllegalArgumentException("非法序列化对象");
        }

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos);) {
            oos.writeObject(object);
            return bos.toByteArray();
        } catch (IOException e) {
            throw new serializeException("序列化对象【{}】时发生异常", object);
        }
    }
        @Override
    public <T> T deserialize(byte[] bytes, Class<T> clazz) {
        if (bytes == null || clazz == null){
            return null;
        }

            try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
                 ObjectInputStream objectInputStream = new ObjectInputStream(bis);) {
                try {
                    return (T)objectInputStream.readObject();
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                }
            } catch (IOException e) {
                throw new serializeException("反序列化对象【{}】时发生异常", clazz);
            }

    }
}