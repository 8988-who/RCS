package com.wms.agv.sdk.dto;

import java.io.Serializable;

/**
 * 继续任务请求。
 */
public class AgvContinueTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String agvTaskCode;

    public String getAgvTaskCode() {
        return agvTaskCode;
    }

    public void setAgvTaskCode(String agvTaskCode) {
        this.agvTaskCode = agvTaskCode;
    }
}
