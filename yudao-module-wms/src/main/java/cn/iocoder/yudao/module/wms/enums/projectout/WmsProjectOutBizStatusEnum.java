package cn.iocoder.yudao.module.wms.enums.projectout;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WmsProjectOutBizStatusEnum {

    DRAFT(0, "草稿"),
    PENDING(1, "待审核"),
    APPROVED(2, "已审核"),
    REJECTED(3, "已驳回");

    private final Integer status;
    private final String name;

}
