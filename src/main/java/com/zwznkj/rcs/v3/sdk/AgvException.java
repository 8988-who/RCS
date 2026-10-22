package com.zwznkj.rcs.v3.sdk;

/**
 * AGV 接口调用异常。
 */
public class AgvException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AgvException(String message) {
        super(message);
    }

    public AgvException(String message, Throwable cause) {
        super(message, cause);
    }
}
