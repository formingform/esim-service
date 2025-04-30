package com.topos.esim.api.response;

public enum RespCode {
    PERMISSION_DENIED(401, "permission denied"),
    TOKEN_EXPIRED(402, "token expired"),
    OTHERS(900, "other error");;

    private int code;

    private String msg;

    RespCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }


    public String getMsg() {
        return msg;
    }

    public static RespCode getByCode(int code) {
        for (RespCode type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return OTHERS;
    }
}
