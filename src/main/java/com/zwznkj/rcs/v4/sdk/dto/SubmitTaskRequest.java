package com.zwznkj.rcs.v4.sdk.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.zwznkj.rcs.v4.sdk.dto.jackson.RobotCodeDeserializer;

import java.io.Serializable;
import java.util.List;

/**
 * RCS 任务下发请求，对应接口 {@code api/robot/controller/task/submit}。
 *
 * <p>示例：
 * <pre>{@code
 * SubmitTaskRequest request = new SubmitTaskRequest();
 * request.setTaskType("PF-LMR-COMMON");
 * request.setRobotCode(Arrays.asList("ROBOT-01"));
 * request.setRobotTaskCode("TASK-001");
 * request.setTargetRoute(Arrays.asList(
 *         new RouteNode("SITE", "P1"),
 *         new RouteNode("SITE", "P2")));
 * }</pre>
 */
public class SubmitTaskRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务模板名，必填，例如 "PF-LMR-COMMON"；取值以 RCS 任务模板配置为准。
     */
    private String taskType;

    /**
     * 目标路径节点列表，必填，至少一个，数组顺序即执行顺序。
     */
    private List<RouteNode> targetRoute;

    /**
     * 机器人类型，可选；为空时 SDK 默认传 "ROBOTS"。
     */
    private String robotType;

    /**
     * 指定机器人编码列表，可选。
     * 支持 {@code []}、单个字符串或空字符串；空字符串按空列表处理，为空时不发送给 RCS，由 RCS 自动分配。
     */
    @JsonDeserialize(using = RobotCodeDeserializer.class)
    private List<String> robotCode;

    /**
     * 任务单号，可选；建议传唯一值，便于后续取消、继续和状态追踪。
     */
    private String robotTaskCode;

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public List<RouteNode> getTargetRoute() {
        return targetRoute;
    }

    public void setTargetRoute(List<RouteNode> targetRoute) {
        this.targetRoute = targetRoute;
    }

    public String getRobotType() {
        return robotType;
    }

    public void setRobotType(String robotType) {
        this.robotType = robotType;
    }

    public List<String> getRobotCode() {
        return robotCode;
    }

    public void setRobotCode(List<String> robotCode) {
        this.robotCode = robotCode;
    }

    public String getRobotTaskCode() {
        return robotTaskCode;
    }

    public void setRobotTaskCode(String robotTaskCode) {
        this.robotTaskCode = robotTaskCode;
    }
}
