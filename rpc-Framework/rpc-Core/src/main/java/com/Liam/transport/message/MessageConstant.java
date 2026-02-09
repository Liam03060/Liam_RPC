package com.Liam.transport.message;

import java.nio.charset.StandardCharsets;

/**
 * @author: Liam
 * @date: 2026-02-06 14:47
 * @desc:
 */
public class MessageConstant {

    public final static byte[] MAGIC = "Liam".getBytes();
    public final static byte VERSION = 1;

    // 头部信息的长度
    public final static short HEADER_LENGTH = (byte)(MAGIC.length + 1 + 2 + 4 + 1 + 1 + 1 + 8);
    // 头部信息长度占用的字节数
    public static final int HEADER_FIELD_LENGTH = 2;

    public final static int MAX_FRAME_LENGTH = 10 *  1024 * 1024;

    public static final int VERSION_LENGTH = 1;

    // 总长度占用的字节数
    public static final int FULL_FIELD_LENGTH = 4;



}

