package com.wms.agv.sdk.dto;

import java.io.Serializable;

/**
 * 地图位置信息同步请求。
 */
public class AgvSyncMapDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String agvAreaCode;

    private String agvRoadwayCode;

    public String getAgvAreaCode() {
        return agvAreaCode;
    }

    public void setAgvAreaCode(String agvAreaCode) {
        this.agvAreaCode = agvAreaCode;
    }

    public String getAgvRoadwayCode() {
        return agvRoadwayCode;
    }

    public void setAgvRoadwayCode(String agvRoadwayCode) {
        this.agvRoadwayCode = agvRoadwayCode;
    }
}
