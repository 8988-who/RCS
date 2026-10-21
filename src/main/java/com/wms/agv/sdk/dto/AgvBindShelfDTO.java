package com.wms.agv.sdk.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 储位货架绑定/解绑请求。
 */
public class AgvBindShelfDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String agvCode;

    private String itemCarNo;

    private String isEmptyShelf;

    private String onlineType;

    private String abnormalType;

    private String itemModelCode;

    private BigDecimal itemQty;

    private String isBind;

    public String getAgvCode() {
        return agvCode;
    }

    public void setAgvCode(String agvCode) {
        this.agvCode = agvCode;
    }

    public String getItemCarNo() {
        return itemCarNo;
    }

    public void setItemCarNo(String itemCarNo) {
        this.itemCarNo = itemCarNo;
    }

    public String getIsEmptyShelf() {
        return isEmptyShelf;
    }

    public void setIsEmptyShelf(String isEmptyShelf) {
        this.isEmptyShelf = isEmptyShelf;
    }

    public String getOnlineType() {
        return onlineType;
    }

    public void setOnlineType(String onlineType) {
        this.onlineType = onlineType;
    }

    public String getAbnormalType() {
        return abnormalType;
    }

    public void setAbnormalType(String abnormalType) {
        this.abnormalType = abnormalType;
    }

    public String getItemModelCode() {
        return itemModelCode;
    }

    public void setItemModelCode(String itemModelCode) {
        this.itemModelCode = itemModelCode;
    }

    public BigDecimal getItemQty() {
        return itemQty;
    }

    public void setItemQty(BigDecimal itemQty) {
        this.itemQty = itemQty;
    }

    public String getIsBind() {
        return isBind;
    }

    public void setIsBind(String isBind) {
        this.isBind = isBind;
    }
}
