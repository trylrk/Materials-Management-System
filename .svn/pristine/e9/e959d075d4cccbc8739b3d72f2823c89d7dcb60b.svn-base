package cn.iocoder.yudao.module.wms.controller.admin.product.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 产品分页 Request VO")
@Data
public class WmsProductPageReqVO extends PageParam {

    @Schema(description = "产品名称，模糊匹配", example = "水泥")
    private String name;

    @Schema(description = "单位ID", example = "1")
    private Long unitId;

    @Schema(description = "项目ID", example = "0")
    private Long projectId;

    @Schema(description = "状态(0-禁用,1-启用)", example = "1")
    private Integer status;

    @Schema(description = "创建时间范围")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
