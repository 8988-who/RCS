package com.wms.agv.sdk.spring;

import com.wms.agv.sdk.AgvClient;
import com.wms.agv.sdk.AgvDictItem;
import com.wms.agv.sdk.AgvResult;
import com.wms.agv.sdk.dto.AgvBindShelfDTO;
import com.wms.agv.sdk.dto.AgvCancelTaskDTO;
import com.wms.agv.sdk.dto.AgvContinueTaskDTO;
import com.wms.agv.sdk.dto.AgvCreateTaskDTO;
import com.wms.agv.sdk.dto.AgvPriorityTaskDTO;
import com.wms.agv.sdk.dto.AgvSyncMapDTO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 可选 REST 接口，路径与原 AgvController 保持一致，可通过 agv.api.base-path 修改前缀。
 */
@RestController
@RequestMapping("${agv.api.base-path:/business/agv}")
public class AgvSdkController {

    private final AgvClient agvClient;

    public AgvSdkController(AgvClient agvClient) {
        this.agvClient = agvClient;
    }

    @PostMapping("/syncMapDatas")
    public AgvResult<List<AgvDictItem>> syncMapDatas(@RequestBody AgvSyncMapDTO dto) {
        return agvClient.syncMapDatas(dto);
    }

    @PostMapping("/commonRequest/{methodName}")
    public AgvResult<Object> commonRequest(@PathVariable String methodName,
                                           @RequestBody(required = false) Map<String, Object> params) {
        return agvClient.commonRequest(methodName, params);
    }

    @PostMapping("/bindShelf")
    public AgvResult<Void> bindShelf(@RequestBody AgvBindShelfDTO dto) {
        return agvClient.bindShelf(dto);
    }

    @PostMapping("/createTask")
    public AgvResult<Void> createTask(@RequestBody AgvCreateTaskDTO dto) {
        return agvClient.createTask(dto);
    }

    @PostMapping("/continueTask")
    public AgvResult<Void> continueTask(@RequestBody AgvContinueTaskDTO dto) {
        return agvClient.continueTask(dto);
    }

    @PostMapping("/cancelTask")
    public AgvResult<Void> cancelTask(@RequestBody AgvCancelTaskDTO dto) {
        return agvClient.cancelTask(dto);
    }

    @PostMapping("/priorityTask")
    public AgvResult<Void> priorityTask(@RequestBody AgvPriorityTaskDTO dto) {
        return agvClient.priorityTask(dto);
    }
}
