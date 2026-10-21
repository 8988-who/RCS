package com.wms.agv.sdk;

import com.wms.agv.sdk.dto.AgvBindShelfDTO;
import com.wms.agv.sdk.dto.AgvCancelTaskDTO;
import com.wms.agv.sdk.dto.AgvContinueTaskDTO;
import com.wms.agv.sdk.dto.AgvCreateTaskDTO;
import com.wms.agv.sdk.dto.AgvPriorityTaskDTO;
import com.wms.agv.sdk.dto.AgvSyncMapDTO;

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
    private static final String API_CONTINUE_TASK = "continueTask";
    private static final String API_CANCEL_TASK = "cancelTask";
    private static final String API_SET_PRIORITY = "setTaskPriority";

    private static final String MSG_OPERATE_ERROR = "操作失败:发生错误";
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
                return AgvResult.fail(MSG_OPERATE_ERROR);
            }
            return AgvResult.<Void>ok(null, "操作成功");
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV储位货架绑定解绑失败", e);
            return AgvResult.fail(MSG_OPERATE_ERROR);
        }
    }

    @Override
    public AgvResult<Void> createTask(AgvCreateTaskDTO dto) {
        try {
            if (dto == null) {
                return AgvResult.fail("参数不能为空");
            }
            if (isBlank(dto.getCreateTaskStart())) {
                return AgvResult.fail("起点不能为空");
            }
            if (isBlank(dto.getCreateTaskEnd())) {
                return AgvResult.fail("终点不能为空");
            }
            if (isBlank(dto.getCreateTaskTempCpde())) {
                return AgvResult.fail("任务模板不能为空");
            }
            if (isBlank(dto.getCreateTaskLevel())) {
                return AgvResult.fail("优先级不能为空");
            }
            if (isBlank(dto.getCreateTaskCode())) {
                return AgvResult.fail("AGV编号不能为空");
            }
            String[] start = splitPosition(dto.getCreateTaskStart());
            if (start == null) {
                return AgvResult.fail("起点格式不正确");
            }
            String[] end = splitPosition(dto.getCreateTaskEnd());
            if (end == null) {
                return AgvResult.fail("终点格式不正确");
            }

            Map<String, Object> params = new LinkedHashMap<>();
            params.put("reqCode", uuid32());
            params.put("taskTyp", dto.getCreateTaskTempCpde());
            params.put("priority", dto.getCreateTaskLevel());
            params.put("agvCode", dto.getCreateTaskCode());
            params.put("podCode", dto.getPodCode());

            List<Map<String, Object>> positionCodePath = new ArrayList<>();
            positionCodePath.add(position(start));
            positionCodePath.add(position(end));
            params.put("positionCodePath", positionCodePath);

            AgvResult<Object> result = doRequest(API_CREATE_TASK, params);
            if (!result.isSuccess()) {
                return AgvResult.fail(MSG_OPERATE_ERROR);
            }
            return AgvResult.<Void>ok(null, "操作成功");
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV创建任务失败", e);
            return AgvResult.fail(MSG_OPERATE_ERROR);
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
                return AgvResult.fail(MSG_OPERATE_ERROR);
            }
            return AgvResult.<Void>ok(null, "操作成功");
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV继续任务失败", e);
            return AgvResult.fail(MSG_OPERATE_ERROR);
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
                return AgvResult.fail(MSG_OPERATE_ERROR);
            }
            return AgvResult.<Void>ok(null, "操作成功");
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV取消任务失败", e);
            return AgvResult.fail(MSG_OPERATE_ERROR);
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
                return AgvResult.fail(MSG_OPERATE_ERROR);
            }
            return AgvResult.<Void>ok(null, "操作成功");
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "AGV任务优先级设置失败", e);
            return AgvResult.fail(MSG_OPERATE_ERROR);
        }
    }

    private AgvResult<Object> doRequest(String methodName, Map<String, Object> params) {
        String body = transport.post(methodName, params);
        Object parsed = Json.parse(body);
        if (!(parsed instanceof Map)) {
            return AgvResult.fail("AGV系统返回数据格式错误");
        }
        Map<?, ?> result = (Map<?, ?>) parsed;
        String code = asString(result.get("code"));
        String message = asString(result.get("message"));
        if ("0".equals(code)) {
            return AgvResult.ok(result.get("data"), message);
        }
        return AgvResult.fail("AGV系统" + (message == null ? "" : message));
    }

    private static Map<String, Object> position(String[] point) {
        Map<String, Object> position = new LinkedHashMap<>();
        position.put("positionCode", point[0]);
        position.put("type", point[1]);
        return position;
    }

    private static String[] splitPosition(String value) {
        String[] parts = value.split("\\$", -1);
        if (parts.length != 2 || isBlank(parts[0]) || isBlank(parts[1])) {
            return null;
        }
        return parts;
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
