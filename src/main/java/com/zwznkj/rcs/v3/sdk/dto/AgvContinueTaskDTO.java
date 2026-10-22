package com.zwznkj.rcs.v3.sdk.dto;

import java.io.Serializable;

/**
 * 继续任务请求。
 */
public class AgvContinueTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 要继续的任务号，必填，对应 RCS 的 taskCode。
     */
    private String agvTaskCode;

    public String getAgvTaskCode() {
        return agvTaskCode;
    }

    public void setAgvTaskCode(String agvTaskCode) {
        this.agvTaskCode = agvTaskCode;
    }
}
