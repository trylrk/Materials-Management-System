package cn.iocoder.yudao.module.wms.controller.admin.materialout.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 材料出库分页 Request VO")
@Data
public class MaterialOutPageReqVO extends cn.iocoder.yudao.framework.common.pojo.PageParam {

    @Schema(description = "编号列表", example = "[1, 2, 3]")
    private List<Long> ids;

    @Schema(description = "出库单号", example = "OUT20260417001")
    private String outNo;

    @Schema(description = "出库方式(1-单独,2-按产品领料)", example = "1")
    private Integer outMode;

    @Schema(description = "项目ID", example = "10")
    private Long projectId;

    @Schema(description = "业务状态(0-草稿,1-已确认,2-已作废)", example = "0")
    private Integer bizStatus;

    @Schema(description = "状态(0-禁用,1-启用)", example = "1")
    private Integer status;

    @Schema(description = "出库时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] outDate;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
