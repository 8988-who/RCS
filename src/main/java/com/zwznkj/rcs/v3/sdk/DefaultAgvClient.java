package com.zwznkj.rcs.v3.sdk;

import com.zwznkj.rcs.v3.sdk.dto.AgvBindShelfDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvCancelTaskDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvContinueTaskDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvCreateTaskDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvPositionDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvPriorityTaskDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvQueryTaskStatusDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvSyncMapDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvTaskStatusDTO;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 默认 AGV 客户端实现，接口行为与原 AgvController 保持一致。
 */
public class DefaultAgvClient implements AgvClient {

    private static final System.Logger LOG = System.getLogger(DefaultAgvClient.class.getName());

    private static final String API_SYNC_MAP = "syncMapDatas";
    private static final String API_BIND_POD = "bindPodAndBerth";
    private static final String API_CREATE_TASK = "genAgvSchedulingTask";
    private static final String API_QUERY_TASK_STATUS = "queryTaskStatus";
    private static final String API_CONTINUE_TASK = "continueTask";
    private static final String API_CANCEL_TASK = "cancelTask";
    private static final String API_SET_PRIORITY = "setTaskPriority";

    private static final String MSG_MAP_ERROR = "获取失败:发生错误";

    private final AgvClientConfig config;
    private final HttpTransport transport;

    public DefaultAgvClient(AgvClientConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config 不能为空");
        }
        this.config = config;
        this.transport = new HttpTransport(config);
    }

    @Override
    public AgvResult<List<AgvDictItem>> syncMapDatas(AgvSyncMapDTO dto) {
        List<AgvDictItem> items = new ArrayList<>();
        try {
            String filter = null;
            String filterArea = null;
            if (dto != null) {
                if (!isBlank(dto.getAgvAreaCode())) {
                    filter = dto.getAgvAreaCode();
                    filterArea = "1";
                }
                if (!isBlank(dto.getAgvRoadwayCode())) {
                    filter = dto.getAgvRoadwayCode();
                }
            }
            if (isBlank(filter)) {
                return AgvResult.ok(items, "获取成功");
            }
            if (isBlank(config.getMapCode())) {
                return AgvResult.fail(items, "地图名称系统参数未配置");
            }

            Map<String, Object> params = new LinkedHashMap<>();
            params.put("reqCode", uuid32());
            params.put("mapShortName", config.getMapCode());

            AgvResult<Object> result = doRequest(API_SYNC_MAP, params);
            if (!result.isSuccess() || !(result.getData() instanceof List)) {
                return AgvResult.fail(MSG_MAP_ERROR);
            }
            List<?> data = (List<?>) result.getData();
            if (data.isEmpty()) {
                return AgvResult.fail(MSG_MAP_ERROR);
            }
            for (Object element : data) {
                if (!(element instanceof Map)) {
                    continue;
                }
                Map<?, ?> map = (Map<?, ?>) element;
                if (!filter.equals(asString(map.get("areaCode")))) {
                    continue;
                }
                if (!isBlank(filterArea) && !filterArea.equals(asString(map.get("dataTyp")))) {
                    continue;
                }
                String mapDataCode = asString(map.get("mapDataCode"));
                if (!isBlank(mapDataCode)) {
                    items.add(new AgvDictItem(mapDataCode, mapDataCode));
                }
            }
            return AgvResult.ok(items, "获取成功");
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV地图位置信息同步失败", e);
            return AgvResult.fail(MSG_MAP_ERROR);
        }
    }

    @Override
    public AgvResult<Object> commonRequest(String methodName, Map<String, Object> params) {
        if (isBlank(methodName)) {
            return AgvResult.fail("接口方法名不能为空");
        }
        try {
            return doRequest(methodName.trim(), params == null ? new LinkedHashMap<>() : params);
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV通用请求[" + methodName + "]失败", e);
            return AgvResult.fail("AGV接口请求失败:" + e.getMessage());
        }
    }

    @Override
    public AgvResult<Void> bindShelf(AgvBindShelfDTO dto) {
        try {
            if (dto == null) {
                return AgvResult.fail("参数不能为空");
            }
            if (isBlank(dto.getAgvCode())) {
                return AgvResult.fail("AGV储位编号不能为空");
            }
            if (isBlank(dto.getItemCarNo())) {
                return AgvResult.fail("货架编号不能为空");
            }
            if (isBlank(dto.getIsEmptyShelf())) {
                return AgvResult.fail("是否空货架不能为空");
            }
            if (isBlank(dto.getIsBind())) {
                return AgvResult.fail("是否绑定解绑不能为空");
            }

            String indBind;
            if ("Y".equals(dto.getIsBind())) {
                indBind = "1";
            } else if ("N".equals(dto.getIsBind())) {
                indBind = "0";
            } else {
                return AgvResult.<Void>ok(null, "操作成功");
            }

            Map<String, Object> params = new LinkedHashMap<>();
            params.put("reqCode", uuid32());
            params.put("podCode", dto.getItemCarNo());
            params.put("positionCode", dto.getAgvCode());
            params.put("indBind", indBind);

            AgvResult<Object> result = doRequest(API_BIND_POD, params);
            if (!result.isSuccess()) {
                return AgvResult.fail(result.getMsg());
            }
            return AgvResult.<Void>ok(null, "操作成功");
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV储位货架绑定解绑失败", e);
            return AgvResult.fail("AGV接口请求失败:" + e.getMessage());
        }
    }

    @Override
    public AgvResult<Void> createTask(AgvCreateTaskDTO dto) {
        try {
            if (dto == null) {
                return AgvResult.fail("参数不能为空");
            }
            if (isBlank(dto.getTaskTyp())) {
                return AgvResult.fail("任务类型不能为空");
            }
            List<AgvPositionDTO> points = dto.getPositionCodePath();
            if (points == null || points.isEmpty()) {
                return AgvResult.fail("路径不能为空");
            }

            List<Map<String, Object>> positionCodePath = new ArrayList<>();
            for (AgvPositionDTO point : points) {
                if (point == null || isBlank(point.getPositionCode()) || isBlank(point.getType())) {
                    return AgvResult.fail("路径格式不正确");
                }
                Map<String, Object> position = new LinkedHashMap<>();
                position.put("positionCode", point.getPositionCode());
                position.put("type", point.getType());
                positionCodePath.add(position);
            }

            Map<String, Object> params = new LinkedHashMap<>();
            params.put("reqCode", uuid32());
            if (!isBlank(dto.getTaskCode())) {
                params.put("taskCode", dto.getTaskCode());
            }
            params.put("taskTyp", dto.getTaskTyp());
            if (!isBlank(dto.getPriority())) {
                params.put("priority", dto.getPriority());
            }
            if (!isBlank(dto.getAgvCode())) {
                params.put("agvCode", dto.getAgvCode());
            }
            if (!isBlank(dto.getPodCode())) {
                params.put("podCode", dto.getPodCode());
            }
            params.put("positionCodePath", positionCodePath);

            AgvResult<Object> result = doRequest(API_CREATE_TASK, params);
            if (!result.isSuccess()) {
                return AgvResult.fail(result.getMsg());
            }
            return AgvResult.<Void>ok(null, "操作成功");
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV创建任务失败", e);
            return AgvResult.fail("AGV接口请求失败:" + e.getMessage());
        }
    }

    @Override
    public AgvResult<List<AgvTaskStatusDTO>> queryTaskStatus(AgvQueryTaskStatusDTO dto) {
        try {
            if (dto == null) {
                return AgvResult.fail("参数不能为空");
            }

            String agvCode = isBlank(dto.getAgvCode()) ? null : dto.getAgvCode().trim();
            List<String> taskCodes = new ArrayList<>();
            if (dto.getTaskCodes() != null) {
                for (String taskCode : dto.getTaskCodes()) {
                    if (!isBlank(taskCode)) {
                        taskCodes.add(taskCode.trim());
                    }
                }
            }
            if (agvCode != null && !taskCodes.isEmpty()) {
                return AgvResult.fail("任务单编号数组与AGV编号只能传其中之一");
            }
            if (agvCode == null && taskCodes.isEmpty()) {
                return AgvResult.fail("任务单编号数组和AGV编号不能同时为空");
            }

            Map<String, Object> params = new LinkedHashMap<>();
            params.put("reqCode", uuid32());
            if (agvCode != null) {
                params.put("agvCode", agvCode);
            }
            if (!taskCodes.isEmpty()) {
                params.put("taskCodes", taskCodes);
            }

            AgvResult<Object> result = doRequest(API_QUERY_TASK_STATUS, params);
            if (!result.isSuccess()) {
                return AgvResult.fail(result.getMsg());
            }

            List<AgvTaskStatusDTO> statuses = new ArrayList<>();
            Object data = result.getData();
            if (data != null) {
                if (!(data instanceof List)) {
                    return AgvResult.fail("AGV系统返回数据格式错误");
                }
                for (Object element : (List<?>) data) {
                    if (!(element instanceof Map)) {
                        continue;
                    }
                    Map<?, ?> map = (Map<?, ?>) element;
                    AgvTaskStatusDTO status = new AgvTaskStatusDTO();
                    status.setTaskCode(asString(map.get("taskCode")));
                    status.setTaskStatus(asString(map.get("taskStatus")));
                    status.setAgvCode(asString(map.get("agvCode")));
                    status.setTaskTyp(asString(map.get("taskTyp")));
                    statuses.add(status);
                }
            }
            return AgvResult.ok(statuses, result.getMsg());
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV查询任务状态失败", e);
            return AgvResult.fail("AGV接口请求失败:" + e.getMessage());
        }
    }

    @Override
    public AgvResult<Void> continueTask(AgvContinueTaskDTO dto) {
        try {
            if (dto == null || isBlank(dto.getAgvTaskCode())) {
                return AgvResult.fail("任务编号不能为空");
            }
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("reqCode", uuid32());
            params.put("taskCode", dto.getAgvTaskCode());

            AgvResult<Object> result = doRequest(API_CONTINUE_TASK, params);
            if (!result.isSuccess()) {
                return AgvResult.fail(result.getMsg());
            }
            return AgvResult.<Void>ok(null, "操作成功");
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV继续任务失败", e);
            return AgvResult.fail("AGV接口请求失败:" + e.getMessage());
        }
    }

    @Override
    public AgvResult<Void> cancelTask(AgvCancelTaskDTO dto) {
        try {
            if (dto == null || isBlank(dto.getAgvTaskCodeCancel())) {
                return AgvResult.fail("任务编号不能为空");
            }
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("reqCode", uuid32());
            params.put("taskCode", dto.getAgvTaskCodeCancel());

            AgvResult<Object> result = doRequest(API_CANCEL_TASK, params);
            if (!result.isSuccess()) {
                return AgvResult.fail(result.getMsg());
            }
            return AgvResult.<Void>ok(null, "操作成功");
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV取消任务失败", e);
            return AgvResult.fail("AGV接口请求失败:" + e.getMessage());
        }
    }

    @Override
    public AgvResult<Void> priorityTask(AgvPriorityTaskDTO dto) {
        try {
            if (dto == null || isBlank(dto.getAgvTaskCodePriority())) {
                return AgvResult.fail("任务编号不能为空");
            }
            if (isBlank(dto.getAgvTaskLevelPriority())) {
                return AgvResult.fail("优先级不能为空");
            }

            Map<String, Object> priority = new LinkedHashMap<>();
            priority.put("priority", dto.getAgvTaskLevelPriority());
            priority.put("taskCode", dto.getAgvTaskCodePriority());

            List<Map<String, Object>> priorities = new ArrayList<>();
            priorities.add(priority);

            Map<String, Object> params = new LinkedHashMap<>();
            params.put("reqCode", uuid32());
            params.put("priorities", priorities);

            AgvResult<Object> result = doRequest(API_SET_PRIORITY, params);
            if (!result.isSuccess()) {
                return AgvResult.fail(result.getMsg());
            }
            return AgvResult.<Void>ok(null, "操作成功");
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV任务优先级设置失败", e);
            return AgvResult.fail("AGV接口请求失败:" + e.getMessage());
        }
    }

    private AgvResult<Object> doRequest(String methodName, Map<String, Object> params) {
        String body = transport.post(methodName, params);
        Object parsed = Json.parse(body);
        if (!(parsed instanceof Map)) {
            LOG.log(System.Logger.Level.ERROR,
                    "AGV接口[{0}]返回数据格式错误, response={1}", methodName, body);
            return AgvResult.fail("AGV系统返回数据格式错误");
        }
        Map<?, ?> result = (Map<?, ?>) parsed;
        String code = asString(result.get("code"));
        String message = asString(result.get("message"));
        if ("0".equals(code)) {
            return AgvResult.ok(result.get("data"), message);
        }
        LOG.log(System.Logger.Level.ERROR,
                "AGV接口[{0}]调用失败, code={1}, message={2}, response={3}",
                methodName, code, message, body);
        return AgvResult.fail("AGV系统" + (message == null ? "" : message));
    }

    private static String uuid32() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
