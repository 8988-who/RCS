package com.wms.agv.sdk.dto;

import java.io.Serializable;

/**
 * 取消任务请求。
 */
public class AgvCancelTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String agvTaskCodeCancel;

    public String getAgvTaskCodeCancel() {
        return agvTaskCodeCancel;
    }

    public void setAgvTaskCodeCancel(String agvTaskCodeCancel) {
        this.agvTaskCodeCancel = agvTaskCodeCancel;
    }
}
