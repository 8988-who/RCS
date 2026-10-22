package com.zwznkj.rcs.v4.sdk;

import java.io.Serializable;

/**
 * RCS 接口统一返回结果。
 */
public class RcsResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int SUCCESS = 200;
    public static final int FAIL = 500;

    private int code;
    private String msg;
    private T data;

    public RcsResult() {
    }

    public RcsResult(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> RcsResult<T> ok(T data) {
        return new RcsResult<>(SUCCESS, "操作成功", data);
    }

    public static <T> RcsResult<T> ok(T data, String msg) {
        return new RcsResult<>(SUCCESS, msg, data);
    }

    public static <T> RcsResult<T> fail(String msg) {
        return new RcsResult<>(FAIL, msg, null);
    }

    public boolean isSuccess() {
        return code == SUCCESS;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
