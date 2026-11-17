package com.zwznkj.rcs.v3.sdk.dto;

import java.io.Serializable;

/**
 * 任务状态查询结果，对应 queryTaskStatus 返回 data 数组中的一项。
 */
public class AgvTaskStatusDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务单编号。
     */
    private String taskCode;

    /**
     * 任务状态：
     * 1-已创建，2-正在执行，5-取消完成，9-已结束，10-被打断。
     */
    private String taskStatus;

    /**
     * AGV 编号，任务分配车后有值。
     */
    private String agvCode;

    /**
     * 任务类型。
     */
    private String taskTyp;

    public String getTaskCode() {
        return taskCode;
    }

    public void setTaskCode(String taskCode) {
        this.taskCode = taskCode;
    }

    public String getTaskStatus() {
        return taskStatus;
    }

    public void setTaskStatus(String taskStatus) {
        this.taskStatus = taskStatus;
    }

    public String getAgvCode() {
        return agvCode;
    }

    public void setAgvCode(String agvCode) {
        this.agvCode = agvCode;
    }

    public String getTaskTyp() {
        return taskTyp;
    }

    public void setTaskTyp(String taskTyp) {
        this.taskTyp = taskTyp;
    }
}
