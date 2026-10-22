package com.zwznkj.rcs.v4.sdk;

import com.zwznkj.rcs.v4.sdk.dto.CancelTaskRequest;
import com.zwznkj.rcs.v4.sdk.dto.ContinueTaskRequest;
import com.zwznkj.rcs.v4.sdk.dto.RackBindingRequest;
import com.zwznkj.rcs.v4.sdk.dto.RackUnBindingRequest;
import com.zwznkj.rcs.v4.sdk.dto.RouteNode;
import com.zwznkj.rcs.v4.sdk.dto.SubmitTaskRequest;
import com.zwznkj.rcs.v4.sdk.enums.RcsApi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RCS v4 默认客户端实现。
 */
public class DefaultRcsClient implements RcsClient {

    private static final System.Logger LOG = System.getLogger(DefaultRcsClient.class.getName());

    private static final String ROBOT_TYPE = "ROBOTS";
    private static final String CANCEL_TYPE = "DROP";

    private final RcsClientConfig config;
    private final HttpTransport transport;

    public DefaultRcsClient(RcsClientConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config 不能为空");
        }
        this.config = config;
        this.transport = new HttpTransport(config);
    }

    @Override
    public RcsResult<Object> commonRequest(String apiCode, Map<String, Object> params) {
        RcsApi api = RcsApi.fromCode(apiCode);
        if (api == RcsApi.UNKNOWN) {
            return RcsResult.fail("未找到RCS接口：" + apiCode);
        }
        return commonRequest(api, params);
    }

    @Override
    public RcsResult<Object> commonRequest(RcsApi api, Map<String, Object> params) {
        if (api == null || api == RcsApi.UNKNOWN) {
            return RcsResult.fail("RCS接口枚举未定义");
        }
        return invoke(api, params == null ? new LinkedHashMap<>() : params);
    }

    @Override
    public RcsResult<Object> submitTask(SubmitTaskRequest request) {
        if (request == null) {
            return RcsResult.fail("请求不能为空");
        }
        if (isBlank(request.getTaskType())) {
            return RcsResult.fail("任务类型不能为空");
        }
        List<RouteNode> targetRoute = request.getTargetRoute();
        if (targetRoute == null || targetRoute.isEmpty()) {
            return RcsResult.fail("目标路径不能为空");
        }

        List<Map<String, Object>> route = new ArrayList<>();
        for (RouteNode node : targetRoute) {
            if (node == null || isBlank(node.getType()) || isBlank(node.getCode())) {
                return RcsResult.fail("目标路径格式不正确");
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("type", node.getType());
            item.put("code", node.getCode());
            route.add(item);
        }

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("taskType", request.getTaskType());
        params.put("robotType", isBlank(request.getRobotType()) ? ROBOT_TYPE : request.getRobotType());
        if (request.getRobotCode() != null && !request.getRobotCode().isEmpty()) {
            params.put("robotCode", request.getRobotCode());
        }
        if (!isBlank(request.getRobotTaskCode())) {
            params.put("robotTaskCode", request.getRobotTaskCode());
        }
        params.put("targetRoute", route);
        return invoke(RcsApi.SUBMIT_TASK, params);
    }

    @Override
    public RcsResult<Object> cancelTask(CancelTaskRequest request) {
        if (request == null || isBlank(request.getRobotTaskCode())) {
            return RcsResult.fail("任务单号不能为空");
        }
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("robotTaskCode", request.getRobotTaskCode());
        params.put("cancelType", isBlank(request.getCancelType()) ? CANCEL_TYPE : request.getCancelType());
        return invoke(RcsApi.CANCEL_TASK, params);
    }

    @Override
    public RcsResult<Object> continueTask(ContinueTaskRequest request) {
        if (request == null || isBlank(request.getTriggerType())) {
            return RcsResult.fail("触发类型不能为空");
        }
        if (isBlank(request.getTriggerCode())) {
            return RcsResult.fail("触发编号不能为空");
        }
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("triggerType", request.getTriggerType());
        params.put("triggerCode", request.getTriggerCode());
        return invoke(RcsApi.CONTINUE_TASK, params);
    }

    @Override
    public RcsResult<Object> bindCarrier(RackBindingRequest request) {
        if (request == null || isBlank(request.getCarrierCode())) {
            return RcsResult.fail("货架编码不能为空");
        }
        if (isBlank(request.getSiteCode())) {
            return RcsResult.fail("储位地标码不能为空");
        }
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("carrierCode", request.getCarrierCode());
        params.put("siteCode", request.getSiteCode());
        return invoke(RcsApi.BIND_CARRIER, params);
    }

    @Override
    public RcsResult<Object> unbindCarrier(RackUnBindingRequest request) {
        if (request == null || isBlank(request.getCarrierCode())) {
            return RcsResult.fail("货架编码不能为空");
        }
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("carrierCode", request.getCarrierCode());
        return invoke(RcsApi.UNBIND_CARRIER, params);
    }

    private RcsResult<Object> invoke(RcsApi api, Map<String, Object> params) {
        try {
            return doRequest(api, params);
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR,
                    "RCS接口[" + api.getCode() + "]请求失败", e);
            return RcsResult.fail("RCS接口请求失败:" + e.getMessage());
        }
    }

    private RcsResult<Object> doRequest(RcsApi api, Map<String, Object> params) {
        String body = transport.post(api.getPath(), params);
        Object parsed;
        try {
            parsed = Json.parse(body);
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR,
                    "RCS接口[" + api.getCode() + "]返回内容无法解析，response=" + body, e);
            return RcsResult.fail("RCS系统返回数据格式错误");
        }
        if (!(parsed instanceof Map)) {
            LOG.log(System.Logger.Level.ERROR,
                    "RCS接口[" + api.getCode() + "]返回数据不是JSON对象，response=" + body);
            return RcsResult.fail("RCS系统返回数据格式错误");
        }

        Map<?, ?> result = (Map<?, ?>) parsed;
        String code = asString(result.get("code"));
        String message = asString(result.get("message"));
        Boolean success = asBoolean(result.get("success"));
        boolean ok = (success != null && success) || "0".equals(code) || "SUCCESS".equals(code);
        if (ok) {
            return RcsResult.ok(result.get("data"), message);
        }

        LOG.log(System.Logger.Level.ERROR,
                "RCS接口[" + api.getCode() + "]调用失败" + System.lineSeparator()
                        + "  code     = " + code + System.lineSeparator()
                        + "  message  = " + message + System.lineSeparator()
                        + "  response = " + body);
        return RcsResult.fail("RCS系统" + (message == null ? "" : message));
    }

    private static String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static Boolean asBoolean(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            return Boolean.valueOf((String) value);
        }
        return null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
