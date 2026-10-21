package com.wms.agv.sdk.dto;

import java.io.Serializable;

/**
 * 创建任务请求，起点/终点格式为 positionCode$type。
 */
public class AgvCreateTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String createTaskStart;

    private String createTaskEnd;

    private String createTaskTempCpde;

    private String podCode;

    private String createTaskLevel;

    private String createTaskCode;

    public String getCreateTaskStart() {
        return createTaskStart;
    }

    public void setCreateTaskStart(String createTaskStart) {
        this.createTaskStart = createTaskStart;
    }

    public String getCreateTaskEnd() {
        return createTaskEnd;
    }

    public void setCreateTaskEnd(String createTaskEnd) {
        this.createTaskEnd = createTaskEnd;
    }

    public String getCreateTaskTempCpde() {
        return createTaskTempCpde;
    }

    public void setCreateTaskTempCpde(String createTaskTempCpde) {
        this.createTaskTempCpde = createTaskTempCpde;
    }

    public String getPodCode() {
        return podCode;
    }

    public void setPodCode(String podCode) {
        this.podCode = podCode;
    }

    public String getCreateTaskLevel() {
        return createTaskLevel;
    }

    public void setCreateTaskLevel(String createTaskLevel) {
        this.createTaskLevel = createTaskLevel;
    }

    public String getCreateTaskCode() {
        return createTaskCode;
    }

    public void setCreateTaskCode(String createTaskCode) {
        this.createTaskCode = createTaskCode;
    }
}
