package com.Liam.serialize;

/**
 * @author: Liam
 * @date: 2026-02-11 17:17
 * @desc:
 */
public interface Serializer {

    byte[] serialize(Object object);

    //class 目标类的class对象 T 目标类泛型
    <T> T deserialize(byte[] bytes, Class<T> T);

}
