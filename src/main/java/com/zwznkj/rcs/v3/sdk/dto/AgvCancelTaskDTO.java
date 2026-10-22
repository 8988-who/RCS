package com.zwznkj.rcs.v3.sdk.dto;

import java.io.Serializable;

/**
 * 取消任务请求。
 */
public class AgvCancelTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 要取消的任务号，必填，对应 RCS 的 taskCode。
     */
    private String agvTaskCodeCancel;

    public String getAgvTaskCodeCancel() {
        return agvTaskCodeCancel;
    }

    public void setAgvTaskCodeCancel(String agvTaskCodeCancel) {
        this.agvTaskCodeCancel = agvTaskCodeCancel;
    }
}
