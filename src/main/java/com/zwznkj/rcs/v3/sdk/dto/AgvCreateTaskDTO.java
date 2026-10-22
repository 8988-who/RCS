package com.zwznkj.rcs.v3.sdk.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 创建任务请求，对应 RCS 的 genAgvSchedulingTask 接口。
 *
 * <p>最小请求示例：
 * <pre>{@code
 * AgvCreateTaskDTO task = new AgvCreateTaskDTO();
 * task.setTaskTyp("TPL");
 * task.setPositionCodePath(Arrays.asList(
 *         new AgvPositionDTO("P1", "1"),
 *         new AgvPositionDTO("P2", "1")));
 * }</pre>
 */
public class AgvCreateTaskDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务号，可选。
     * 不传由 RCS 自动生成；如果需要后续取消、查询或幂等控制，建议自己生成并保存，且保证唯一。
     */
    private String taskCode;

    /**
     * 任务类型（任务模板编码），必填。
     * 取值由 RCS 的任务模板配置决定，例如 "TPL"。
     */
    private String taskTyp;

    /**
     * 任务优先级，可选。
     * 为空时不会发送给 RCS，由 RCS 使用默认优先级；具体数值含义以 RCS 配置为准。
     */
    private String priority;

    /**
     * 指定执行任务的 AGV 编号，可选。
     * 为空时不指定 AGV，由 RCS 自动分配。
     */
    private String agvCode;

    /**
     * 货架/料车编号，可选。
     * 为空时不指定货架；是否允许为空取决于任务类型和 RCS 配置。
     */
    private String podCode;

    /**
     * 任务路径点位，必填，至少一个。
     * 数组顺序即执行顺序，每项包含 positionCode（位置码）和 type（点位类型）。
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
