package com.zwznkj.rcs.v3.sdk.dto;

import java.io.Serializable;

/**
 * 任务优先级请求。
 */
public class AgvPriorityTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 要调整优先级的任务号，必填，对应 RCS 的 taskCode。
     */
    private String agvTaskCodePriority;

    /**
     * 调整后的优先级，必填；具体数值含义以 RCS 配置为准。
     */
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
