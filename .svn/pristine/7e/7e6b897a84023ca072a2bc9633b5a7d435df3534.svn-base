package cn.iocoder.yudao.module.wms.controller.admin.toolborrow.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 工具借出归还分页 Request VO")
@Data
public class ToolBorrowPageReqVO extends PageParam {

    @Schema(description = "单号", example = "JH20250418001")
    private String loanNo;

    @Schema(description = "工具ID", example = "13552")
    private Long toolId;

    @Schema(description = "工具名称", example = "李四")
    private String toolName;

    @Schema(description = "借用人名称", example = "张三")
    private String borrowerName;

    @Schema(description = "借出数量")
    private Integer borrowNum;

    @Schema(description = "所属项目ID", example = "1713")
    private Long projectId;

    @Schema(description = "借出时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] borrowTime;

    @Schema(description = "是否归还 0否 1是")
    private Integer returned;

    @Schema(description = "归还时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] returnTime;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}