package com.Liam.rpcEnum;

/**
 * @author: Liam
 * @date: 2026-02-07 15:29
 * @desc:
 */
public enum requestType {

    NORMAL_REQUEST((byte)1, "normal request"),
    HEART_BEAT((byte)2, "heartbeat request");

    private byte id;

    private String type;

    requestType(byte id, String type){
        id = this.id;
        type = this.type;
    }

    public byte getId() {
        return id;
    }

    public String getType() {
        return type;
    }
}
