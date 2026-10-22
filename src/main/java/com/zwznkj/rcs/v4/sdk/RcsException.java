package com.zwznkj.rcs.v4.sdk;

/**
 * RCS 接口调用异常。
 */
public class RcsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RcsException(String message) {
        super(message);
    }

    public RcsException(String message, Throwable cause) {
        super(message, cause);
    }
}
