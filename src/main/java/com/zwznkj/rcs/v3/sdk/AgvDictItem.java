package com.zwznkj.rcs.v3.sdk;

import java.io.Serializable;

/**
 * 地图位置字典项。
 */
public class AgvDictItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private String label;

    private String value;

    public AgvDictItem() {
    }

    public AgvDictItem(String label, String value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
