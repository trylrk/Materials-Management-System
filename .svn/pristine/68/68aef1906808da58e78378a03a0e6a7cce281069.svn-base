package cn.iocoder.yudao.module.wms.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WmsProductCheckBizStatusEnum {

    DRAFT(0, "草稿"),
    CONFIRMED(1, "已确认"),
    CANCELED(2, "已作废");

    private final Integer status;
    private final String name;

    public static String getNameByStatus(Integer status) {
        if (status == null) {
            return "";
        }
        for (WmsProductCheckBizStatusEnum value : values()) {
            if (value.getStatus().equals(status)) {
                return value.getName();
            }
        }
        return "";
    }
}
