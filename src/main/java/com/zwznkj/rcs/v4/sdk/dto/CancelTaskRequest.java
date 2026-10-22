package com.zwznkj.rcs.v4.sdk.dto;

import java.io.Serializable;

/**
 * RCS 任务取消请求，对应接口 {@code api/robot/controller/task/cancel}。
 */
public class CancelTaskRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 要取消的任务单号，必填，对应下发时的 robotTaskCode。
     */
    private String robotTaskCode;

    /**
     * 取消类型，可选；为空时 SDK 默认传 "DROP"。
     */
    private String cancelType;

    public String getRobotTaskCode() {
        return robotTaskCode;
    }

    public void setRobotTaskCode(String robotTaskCode) {
        this.robotTaskCode = robotTaskCode;
    }

    public String getCancelType() {
        return cancelType;
    }

    public void setCancelType(String cancelType) {
        this.cancelType = cancelType;
    }
}
