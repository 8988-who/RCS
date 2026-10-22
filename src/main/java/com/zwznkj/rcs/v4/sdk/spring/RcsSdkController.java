package com.zwznkj.rcs.v4.sdk.spring;

import com.zwznkj.rcs.v4.sdk.RcsClient;
import com.zwznkj.rcs.v4.sdk.RcsResult;
import com.zwznkj.rcs.v4.sdk.dto.CancelTaskRequest;
import com.zwznkj.rcs.v4.sdk.dto.ContinueTaskRequest;
import com.zwznkj.rcs.v4.sdk.dto.RackBindingRequest;
import com.zwznkj.rcs.v4.sdk.dto.RackUnBindingRequest;
import com.zwznkj.rcs.v4.sdk.dto.SubmitTaskRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 可选 REST 接口，默认路径与原 v4 控制器一致，可通过 rcs.api.base-path 修改前缀。
 */
@RestController
@RequestMapping("${rcs.api.base-path:/api/v1/agv}")
public class RcsSdkController {

    private final RcsClient rcsClient;

    public RcsSdkController(RcsClient rcsClient) {
        this.rcsClient = rcsClient;
    }

    @PostMapping("/commonRequest/{methodName}")
    public RcsResult<Object> commonRequest(@PathVariable String methodName,
                                           @RequestBody(required = false) Map<String, Object> params) {
        return rcsClient.commonRequest(methodName, params);
    }

    @PostMapping("/task/submit")
    public RcsResult<Object> submitTask(@RequestBody SubmitTaskRequest request) {
        return rcsClient.submitTask(request);
    }

    @PostMapping("/task/cancel")
    public RcsResult<Object> cancelTask(@RequestBody CancelTaskRequest request) {
        return rcsClient.cancelTask(request);
    }

    @PostMapping("/task/continue")
    public RcsResult<Object> continueTask(@RequestBody ContinueTaskRequest request) {
        return rcsClient.continueTask(request);
    }

    @PostMapping("/rack/bind")
    public RcsResult<Object> bindCarrier(@RequestBody RackBindingRequest request) {
        return rcsClient.bindCarrier(request);
    }

    @PostMapping("/rack/unbind")
    public RcsResult<Object> unbindCarrier(@RequestBody RackUnBindingRequest request) {
        return rcsClient.unbindCarrier(request);
    }
}
