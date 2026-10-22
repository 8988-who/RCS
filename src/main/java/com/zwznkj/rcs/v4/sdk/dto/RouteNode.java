package com.zwznkj.rcs.v4.sdk.dto;

import java.io.Serializable;

/**
 * 目标路径节点，对应 RCS targetRoute 数组中的一项。
 */
public class RouteNode implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 节点类型，必填。RCS 接受 ZONE（库区）、STACK（巷道）、SITE（储位地标码）等枚举值。
     */
    private String type;

    /**
     * 节点编码，必填。与 type 对应的库区号、巷道号或地标码。
     */
    private String code;

    public RouteNode() {
    }

    public RouteNode(String type, String code) {
        this.type = type;
        this.code = code;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
