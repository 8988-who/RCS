package com.zwznkj.rcs.v3.sdk.dto;

import java.io.Serializable;

/**
 * 地图位置信息同步请求。
 *
 * <p>库区编号和巷道编号至少传一个；两个都不传时接口直接返回空列表。
 */
public class AgvSyncMapDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * AGV 库区编号，用于筛选该库区的地图点位；为空则不按库区筛选。
     */
    private String agvAreaCode;

    /**
     * AGV 巷道编号，用于筛选该巷道的地图点位；与库区编号同时传时以巷道编号为准。
     */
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
