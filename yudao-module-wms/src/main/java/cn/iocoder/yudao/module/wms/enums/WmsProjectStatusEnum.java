package cn.iocoder.yudao.module.wms.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum WmsProjectStatusEnum {

    IN_PROGRESS(0, "进行中"),
    FINISHED(1, "已结束");

    private final Integer value;
    private final String name;

}

