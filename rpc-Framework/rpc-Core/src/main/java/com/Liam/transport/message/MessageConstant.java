package com.Liam.transport.message;

import java.nio.charset.StandardCharsets;

/**
 * @author: Liam
 * @date: 2026-02-06 14:47
 * @desc:
 */
public class MessageConstant {
    public static final byte[] MAGIC = "Liam".getBytes(StandardCharsets.UTF_8);

    public static final byte VERSION = 1;

    public final static short HEADER_LEN = (byte)(MAGIC.length+1+2+4+1+1+8);

    //总长度还不清楚 因为不知道body长度
    public final static short FULL_LEN = 2;


}
