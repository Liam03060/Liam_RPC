package com.Liam.rpcEnum;

/**
 * @author: Liam
 * @date: 2026-02-08 17:02
 * @desc:
 */
public enum RpcResponseCode {

    SUCCESS((byte)1, "Response successfully"),
    FAIL((byte)2, "Response failure");

    private byte code;

    private String desc;

    RpcResponseCode(byte code, String desc){
        code = this.code;
        desc = this.desc;
    }

    public byte getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }


}
