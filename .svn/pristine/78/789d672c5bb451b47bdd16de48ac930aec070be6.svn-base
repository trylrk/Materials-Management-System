package cn.iocoder.yudao.module.wms.controller.admin.project.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 项目分页 Request VO")
@Data
public class WmsProjectPageReqVO extends PageParam {

    @Schema(description = "项目名称，模糊匹配", example = "一期")
    private String name;

    @Schema(description = "项目编号", example = "XM-001")
    private String code;

    @Schema(description = "项目负责人", example = "张三")
    private String managerName;

    @Schema(description = "项目状态（0 进行中，1 已结束）", example = "0")
    private Integer projectStatus;

    @Schema(description = "开始时间范围")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] startTime;

    @Schema(description = "结束时间范围")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] endTime;

}

