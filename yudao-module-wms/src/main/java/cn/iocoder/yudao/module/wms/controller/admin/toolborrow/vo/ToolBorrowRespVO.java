package cn.iocoder.yudao.module.wms.controller.admin.toolborrow.vo;

import cn.iocoder.yudao.framework.excel.core.convert.LocalDateTimeConverter;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 工具借出归还 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ToolBorrowRespVO {

    @Schema(description = "主键ID")
    @ExcelIgnore
    private Long id;

    @Schema(description = "工具ID")
    @ExcelIgnore
    private Long toolId;

    @Schema(description = "单号")
    @ExcelProperty("单号")
    private String loanNo;

    @Schema(description = "所属项目名称")
    @ExcelProperty("所属项目")
    private String projectName;

    @Schema(description = "工具名称", example = "李四")
    @ExcelProperty("工具名称")
    private String toolName;

    @Schema(description = "借用人名称")
    @ExcelProperty("借用人")
    private String borrowerName;

    @Schema(description = "借出数量")
    @ExcelProperty("借用数量")
    private Integer borrowNum;

    @Schema(description = "借出时间")
    @ExcelProperty(value = "借出时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime borrowTime;

    @Schema(description = "是否归还 0否 1是")
    @ExcelProperty("是否归还")
    private String returnedStr;

    @Schema(description = "是否归还 0否 1是")
    @ExcelIgnore
    private Integer returned;

    @Schema(description = "归还时间")
    @ExcelProperty(value = "归还时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime returnTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

}