package com.wms.agv.sdk;

import com.wms.agv.sdk.dto.AgvBindShelfDTO;
import com.wms.agv.sdk.dto.AgvCancelTaskDTO;
import com.wms.agv.sdk.dto.AgvContinueTaskDTO;
import com.wms.agv.sdk.dto.AgvCreateTaskDTO;
import com.wms.agv.sdk.dto.AgvPriorityTaskDTO;
import com.wms.agv.sdk.dto.AgvSyncMapDTO;

import java.util.List;
import java.util.Map;

/**
 * AGV 客户端，对应原 AgvController 暴露的能力。
 */
public interface AgvClient {

    /**
     * 地图位置信息同步。
     */
    AgvResult<List<AgvDictItem>> syncMapDatas(AgvSyncMapDTO dto);

    /**
     * 通用请求，直接透传 methodName 到 AGV 调度系统。
     */
    AgvResult<Object> commonRequest(String methodName, Map<String, Object> params);

    /**
     * 储位货架绑定/解绑。
     */
    AgvResult<Void> bindShelf(AgvBindShelfDTO dto);

    /**
     * 创建任务。
     */
    AgvResult<Void> createTask(AgvCreateTaskDTO dto);

    /**
     * 继续任务。
     */
    AgvResult<Void> continueTask(AgvContinueTaskDTO dto);

    /**
     * 取消任务。
     */
    AgvResult<Void> cancelTask(AgvCancelTaskDTO dto);

    /**
     * 任务优先级。
     */
    AgvResult<Void> priorityTask(AgvPriorityTaskDTO dto);
}
