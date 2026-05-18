package cn.iocoder.yudao.module.wms.controller.admin.projectout.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 项目出库分页 Request VO")
@Data
public class WmsProjectOutPageReqVO extends PageParam {

    @Schema(description = "项目名称", example = "滨江项目")
    private String projectName;

    @Schema(description = "项目编号", example = "XM-001")
    private String projectCode;

    @Schema(description = "出库单号", example = "PO202604280001")
    private String outNo;

    @Schema(description = "项目ID", example = "10")
    private Long projectId;

    @Schema(description = "业务状态(0-草稿,1-待审核,2-已审核,3-已驳回)", example = "1")
    private Integer bizStatus;

    @Schema(description = "状态(0-禁用,1-启用)", example = "1")
    private Integer status;

    @Schema(description = "出库日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] outDate;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
