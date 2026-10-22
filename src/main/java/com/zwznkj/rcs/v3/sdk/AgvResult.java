package com.zwznkj.rcs.v3.sdk;

import java.io.Serializable;

/**
 * AGV 接口统一返回结果，字段结构与 WMS 原有 R 保持一致。
 */
public class AgvResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int SUCCESS = 200;
    public static final int FAIL = 500;

    private int code;

    private String msg;

    private T data;

    public AgvResult() {
    }

    public AgvResult(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> AgvResult<T> ok() {
        return new AgvResult<>(SUCCESS, "操作成功", null);
    }

    public static <T> AgvResult<T> ok(T data) {
        return new AgvResult<>(SUCCESS, "操作成功", data);
    }

    public static <T> AgvResult<T> ok(T data, String msg) {
        return new AgvResult<>(SUCCESS, msg, data);
    }

    public static <T> AgvResult<T> fail() {
        return new AgvResult<>(FAIL, "操作失败", null);
    }

    public static <T> AgvResult<T> fail(String msg) {
        return new AgvResult<>(FAIL, msg, null);
    }

    public static <T> AgvResult<T> fail(T data, String msg) {
        return new AgvResult<>(FAIL, msg, data);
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

    @Override
    public String toString() {
        return "AgvResult{code=" + code + ", msg='" + msg + "', data=" + data + '}';
    }
}
