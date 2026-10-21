package com.wms.agv.sdk.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 创建任务请求，字段与 RCS genAgvSchedulingTask 参数对齐。
 */
public class AgvCreateTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自定义任务号，可选；不传由 RCS 生成
     */
    private String taskCode;

    /**
     * 任务类型/任务模板
     */
    private String taskTyp;

    private String priority;

    private String agvCode;

    private String podCode;

    /**
     * 路径点位，至少一个；每项包含 positionCode 和 type
     */
    private List<AgvPositionDTO> positionCodePath;

    public String getTaskCode() {
        return taskCode;
    }

    public void setTaskCode(String taskCode) {
        this.taskCode = taskCode;
    }

    public String getTaskTyp() {
        return taskTyp;
    }

    public void setTaskTyp(String taskTyp) {
        this.taskTyp = taskTyp;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getAgvCode() {
        return agvCode;
    }

    public void setAgvCode(String agvCode) {
        this.agvCode = agvCode;
    }

    public String getPodCode() {
        return podCode;
    }

    public void setPodCode(String podCode) {
        this.podCode = podCode;
    }

    public List<AgvPositionDTO> getPositionCodePath() {
        return positionCodePath;
    }

    public void setPositionCodePath(List<AgvPositionDTO> positionCodePath) {
        this.positionCodePath = positionCodePath;
    }
}
