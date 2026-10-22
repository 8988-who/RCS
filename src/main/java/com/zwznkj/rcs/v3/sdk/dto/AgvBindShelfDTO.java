package com.zwznkj.rcs.v3.sdk.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 储位货架绑定/解绑请求。
 *
 * <p>当前实现只使用 agvCode、itemCarNo、isBind 三个字段调用 RCS；
 * 其余字段为兼容旧接口保留，不参与 RCS 请求。
 */
public class AgvBindShelfDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * AGV 储位编号，必填，对应 RCS 的 positionCode。
     */
    private String agvCode;

    /**
     * 货架编号，必填，对应 RCS 的 podCode。
     */
    private String itemCarNo;

    /**
     * 是否空货架，Y/N，必填（保留字段，当前不参与 RCS 请求）。
     */
    private String isEmptyShelf;

    /**
     * 上线类型（保留字段，当前不参与 RCS 请求）。
     */
    private String onlineType;

    /**
     * 异常类型（保留字段，当前不参与 RCS 请求）。
     */
    private String abnormalType;

    /**
     * 物料型号（保留字段，当前不参与 RCS 请求）。
     */
    private String itemModelCode;

    /**
     * 物料数量（保留字段，当前不参与 RCS 请求）。
     */
    private BigDecimal itemQty;

    /**
     * 是否绑定，必填：Y=绑定，N=解绑。
     */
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
