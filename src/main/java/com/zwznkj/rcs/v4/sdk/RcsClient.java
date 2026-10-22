package com.zwznkj.rcs.v4.sdk;

import com.zwznkj.rcs.v4.sdk.dto.CancelTaskRequest;
import com.zwznkj.rcs.v4.sdk.dto.ContinueTaskRequest;
import com.zwznkj.rcs.v4.sdk.dto.RackBindingRequest;
import com.zwznkj.rcs.v4.sdk.dto.RackUnBindingRequest;
import com.zwznkj.rcs.v4.sdk.dto.SubmitTaskRequest;
import com.zwznkj.rcs.v4.sdk.enums.RcsApi;

import java.util.Map;

/**
 * RCS v4 客户端，覆盖任务下发/取消/继续、货架绑定/解绑和通用请求。
 */
public interface RcsClient {

    /**
     * 通用请求：按接口编码（如 AGV_submitTask）查找 RCS 接口并调用。
     */
    RcsResult<Object> commonRequest(String apiCode, Map<String, Object> params);

    /**
     * 通用请求：直接指定接口枚举。
     */
    RcsResult<Object> commonRequest(RcsApi api, Map<String, Object> params);

    /**
     * 任务下发。
     */
    RcsResult<Object> submitTask(SubmitTaskRequest request);

    /**
     * 任务取消。
     */
    RcsResult<Object> cancelTask(CancelTaskRequest request);

    /**
     * 任务继续执行。
     */
    RcsResult<Object> continueTask(ContinueTaskRequest request);

    /**
     * 货架（载具）与站点绑定。
     */
    RcsResult<Object> bindCarrier(RackBindingRequest request);

    /**
     * 货架（载具）解绑。
     */
    RcsResult<Object> unbindCarrier(RackUnBindingRequest request);
}
