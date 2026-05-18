package cn.iocoder.yudao.module.wms.enums.projectout;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WmsProjectOutItemTypeEnum {

    PRODUCT("product", "产品"),
    MATERIAL("material", "材料");

    private final String type;
    private final String name;

    public static WmsProjectOutItemTypeEnum valueOfType(String type) {
        for (WmsProjectOutItemTypeEnum itemType : values()) {
            if (itemType.getType().equals(type)) {
                return itemType;
            }
        }
        return null;
    }

}
