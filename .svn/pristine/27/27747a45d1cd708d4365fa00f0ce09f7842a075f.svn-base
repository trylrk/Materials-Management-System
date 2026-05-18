package cn.iocoder.yudao.module.wms.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WmsProductInTypeEnum {

    PURCHASE(1, "采购入库"),
    PRODUCTION(2, "生产入库"),
    RETURN(3, "退货入库");

    private final Integer type;
    private final String name;

    public static String getNameByType(Integer type) {
        if (type == null) {
            return "";
        }
        for (WmsProductInTypeEnum value : values()) {
            if (value.getType().equals(type)) {
                return value.getName();
            }
        }
        return "";
    }
}
