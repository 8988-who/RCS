package com.zwznkj.rcs.v4.sdk.enums;

/**
 * RCS v4 出站接口注册表。
 */
public enum RcsApi {

    /**
     * 任务下发
     */
    SUBMIT_TASK("AGV_submitTask", "api/robot/controller/task/submit"),

    /**
     * 任务取消
     */
    CANCEL_TASK("AGV_cancelTask", "api/robot/controller/task/cancel"),

    /**
     * 任务继续执行
     */
    CONTINUE_TASK("AGV_continueTask", "api/robot/controller/task/extend/continue"),

    /**
     * 货架（载具）与站点绑定
     */
    BIND_CARRIER("AGV_bindCarrier", "api/robot/controller/carrier/bind"),

    /**
     * 货架（载具）解绑
     */
    UNBIND_CARRIER("AGV_unbindCarrier", "api/robot/controller/carrier/unbind"),

    /**
     * 未匹配到任何已知接口
     */
    UNKNOWN(null, null);

    private final String code;
    private final String path;

    RcsApi(String code, String path) {
        this.code = code;
        this.path = path;
    }

    public String getCode() {
        return code;
    }

    public String getPath() {
        return path;
    }

    /**
     * 按接口编码查找（大小写不敏感），未匹配返回 {@link #UNKNOWN}。
     *
     * @param code 接口编码，例如 "AGV_submitTask"
     */
    public static RcsApi fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return UNKNOWN;
        }
        for (RcsApi api : values()) {
            if (api != UNKNOWN && api.code != null && api.code.equalsIgnoreCase(code.trim())) {
                return api;
            }
        }
        return UNKNOWN;
    }
}
