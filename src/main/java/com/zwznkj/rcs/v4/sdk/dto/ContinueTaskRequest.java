package com.zwznkj.rcs.v4.sdk.dto;

import java.io.Serializable;

/**
 * RCS 任务继续执行请求，对应接口 {@code api/robot/controller/task/extend/continue}。
 */
public class ContinueTaskRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 触发编号，必填。与 triggerType 对应，例如站点号、载具号、车号或任务链编号。
     */
    private String triggerCode;

    /**
     * 触发类型，必填。SITE=站点编号，CARRIER=载具编号，ROBOT=车号，TASK=任务链编号。
     */
    private String triggerType;

    public String getTriggerCode() {
        return triggerCode;
    }

    public void setTriggerCode(String triggerCode) {
        this.triggerCode = triggerCode;
    }

    public String getTriggerType() {
        return triggerType;
    }

    public void setTriggerType(String triggerType) {
        this.triggerType = triggerType;
    }
}
