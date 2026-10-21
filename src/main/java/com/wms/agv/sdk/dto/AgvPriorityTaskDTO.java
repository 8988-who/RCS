package com.wms.agv.sdk.dto;

import java.io.Serializable;

/**
 * 任务优先级请求。
 */
public class AgvPriorityTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String agvTaskCodePriority;

    private String agvTaskLevelPriority;

    public String getAgvTaskCodePriority() {
        return agvTaskCodePriority;
    }

    public void setAgvTaskCodePriority(String agvTaskCodePriority) {
        this.agvTaskCodePriority = agvTaskCodePriority;
    }

    public String getAgvTaskLevelPriority() {
        return agvTaskLevelPriority;
    }

    public void setAgvTaskLevelPriority(String agvTaskLevelPriority) {
        this.agvTaskLevelPriority = agvTaskLevelPriority;
    }
}
