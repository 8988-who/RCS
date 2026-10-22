package com.zwznkj.rcs.v4.sdk.dto;

import java.io.Serializable;

/**
 * RCS 货架（载具）与站点绑定请求，对应接口 {@code api/robot/controller/carrier/bind}。
 */
public class RackBindingRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 货架编码，必填。
     */
    private String carrierCode;

    /**
     * 储位地标码，必填。
     */
    private String siteCode;

    public String getCarrierCode() {
        return carrierCode;
    }

    public void setCarrierCode(String carrierCode) {
        this.carrierCode = carrierCode;
    }

    public String getSiteCode() {
        return siteCode;
    }

    public void setSiteCode(String siteCode) {
        this.siteCode = siteCode;
    }
}
