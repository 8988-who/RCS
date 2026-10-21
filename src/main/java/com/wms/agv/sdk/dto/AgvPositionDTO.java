package com.wms.agv.sdk.dto;

import java.io.Serializable;

/**
 * 任务路径点位。
 */
public class AgvPositionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String positionCode;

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
