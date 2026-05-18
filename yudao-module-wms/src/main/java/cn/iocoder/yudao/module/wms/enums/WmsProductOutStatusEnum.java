package cn.iocoder.yudao.module.wms.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WmsProductOutStatusEnum {

    DRAFT(0, "草稿"),
    SUBMITTED(1, "已提交"),
    AUDITED(2, "已审核"),
    OUTING(3, "出库中"),
    COMPLETED(4, "出库完成");

    private final Integer status;
    private final String name;

    public static String getNameByStatus(Integer status) {
        if (status == null) {
            return "";
        }
        for (WmsProductOutStatusEnum value : values()) {
            if (value.getStatus().equals(status)) {
                return value.getName();
            }
        }
        return "";
    }
}
