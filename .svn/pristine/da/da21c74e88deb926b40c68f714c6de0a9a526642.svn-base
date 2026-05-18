
package cn.iocoder.yudao.module.wms.controller.admin.material.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 材料分页 Request VO")
@Data
public class WmsMaterialPageReqVO extends PageParam {

    @Schema(description = "材料名称，模糊匹配", example = "钢筋")
    private String name;

    @Schema(description = "材料类型(1-主材,2-辅材)", example = "1")
    private Integer materialType;

    @Schema(description = "单位ID", example = "1")
    private Long unitId;

    @Schema(description = "状态(0-禁用,1-启用)", example = "1")
    private Integer status;

    @Schema(description = "创建时间范围")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}

