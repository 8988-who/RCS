package com.zwznkj.rcs.v3.sdk.dto;

import java.io.Serializable;

/**
 * 任务路径上的一个点位，对应 RCS positionCodePath 数组中的一项。
 */
public class AgvPositionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 位置码/地标码，对应 RCS 地图上的点位编号，例如 "P1"。
     */
    private String positionCode;

    /**
     * 点位类型，按 RCS 任务模板约定填写，例如取货点、放货点、起点、终点。
     * 具体枚举值以现场 RCS 配置为准。
     */
    private String type;

    public AgvPositionDTO() {
    }

    public AgvPositionDTO(String positionCode, String type) {
        this.positionCode = positionCode;
        this.type = type;
    }

    public String getPositionCode() {
        return positionCode;
    }

    public void setPositionCode(String positionCode) {
        this.positionCode = positionCode;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
