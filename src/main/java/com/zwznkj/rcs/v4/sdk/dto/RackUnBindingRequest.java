package com.zwznkj.rcs.v4.sdk.dto;

import java.io.Serializable;

/**
 * RCS 货架（载具）解绑请求，对应接口 {@code api/robot/controller/carrier/unbind}。
 */
public class RackUnBindingRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 货架编码，必填。
     */
    private String carrierCode;

    public String getCarrierCode() {
        return carrierCode;
    }

    public void setCarrierCode(String carrierCode) {
        this.carrierCode = carrierCode;
    }
}
