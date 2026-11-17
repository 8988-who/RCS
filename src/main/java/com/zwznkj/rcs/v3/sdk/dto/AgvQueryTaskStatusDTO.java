package com.zwznkj.rcs.v3.sdk.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 查询任务状态请求，对应 RCS 的 queryTaskStatus 接口。
 *
 * <p>{@code taskCodes} 与 {@code agvCode} 只能传其中一个：</p>
 * <ul>
 *     <li>按任务号查询：传 {@code taskCodes}，支持批量。</li>
 *     <li>按 AGV 查询：传 {@code agvCode}，查询该 AGV 当前任务。</li>
 * </ul>
 */
public class AgvQueryTaskStatusDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * AGV 编号，可选；与 taskCodes 二选一。
     */
    private String agvCode;

    /**
     * 任务单编号数组，可选；与 agvCode 二选一，批量查询只能使用该字段。
     */
    private List<String> taskCodes;

    public String getAgvCode() {
        return agvCode;
    }

    public void setAgvCode(String agvCode) {
        this.agvCode = agvCode;
    }

    public List<String> getTaskCodes() {
        return taskCodes;
    }

    public void setTaskCodes(List<String> taskCodes) {
        this.taskCodes = taskCodes;
    }
}
