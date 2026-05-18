package cn.iocoder.yudao.module.wms.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 物资类型枚举
 *
 * @author Antigravity
 */
@Getter
@AllArgsConstructor
public enum WmsItemTypeEnum {

    PRODUCT("product", "产品"),
    MATERIAL("material", "材料"),
    TOOL("tool", "工机具");

    /**
     * 类型
     */
    private final String type;
    /**
     * 名称
     */
    private final String name;

}
