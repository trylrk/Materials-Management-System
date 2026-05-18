package cn.iocoder.yudao.module.wms.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WmsProductOutTypeEnum {

    PROJECT_OUT(1, "项目出库"),
    OTHER_OUT(2, "其他出库");

    private final Integer type;
    private final String name;

    public static String getNameByType(Integer type) {
        if (type == null) {
            return "";
        }
        for (WmsProductOutTypeEnum value : values()) {
            if (value.getType().equals(type)) {
                return value.getName();
            }
        }
        return "";
    }
}
