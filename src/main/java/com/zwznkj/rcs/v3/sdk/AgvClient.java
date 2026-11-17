package com.zwznkj.rcs.v3.sdk;

import com.zwznkj.rcs.v3.sdk.dto.AgvBindShelfDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvCancelTaskDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvContinueTaskDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvCreateTaskDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvPriorityTaskDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvQueryTaskStatusDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvSyncMapDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvTaskStatusDTO;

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
     * 查询任务状态。
     */
    AgvResult<List<AgvTaskStatusDTO>> queryTaskStatus(AgvQueryTaskStatusDTO dto);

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
