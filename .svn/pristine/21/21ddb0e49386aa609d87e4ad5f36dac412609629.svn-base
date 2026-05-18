package cn.iocoder.yudao.module.wms.controller.admin.tools.vo;

import cn.iocoder.yudao.framework.excel.core.convert.LocalDateTimeConverter;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 工具 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ToolsRespVO {

    @Schema(description = "主键ID")
    @ExcelIgnore
    private Long id;

    @Schema(description = "工具名称", example = "芋艿")
    @ExcelProperty("工具名称")
    private String toolName;

    @Schema(description = "自定义规格1")
    @ExcelIgnore
    private String spec1;

    @Schema(description = "自定义规格2")
    @ExcelIgnore
    private String spec2;

    @Schema(description = "自定义规格3")
    @ExcelIgnore
    private String spec3;

    @Schema(description = "规格合并")
    @ExcelProperty("规格")
    private String spec;

    @Schema(description = "总数")
    @ExcelIgnore
    private Integer totalNum;

    @Schema(description = "总数计算")
    @ExcelProperty("总数")
    private Integer totalStock;

    @Schema(description = "已借出数量")
    @ExcelProperty("已借出")
    private Integer borrowedNum;

    @Schema(description = "剩余数量")
    @ExcelProperty("剩余")
    private Integer stockNum;

    @Schema(description = "工具单位ID")
    @ExcelIgnore
    private Long unitId;

    @Schema(description = "工具单位")
    @ExcelProperty("工具单位")
    private String unitName;

    @Schema(description = "状态（0-禁用 1-启用）")
    @ExcelProperty("状态")
    private String statusName;

    @Schema(description = "状态（0-禁用 1-启用）")
    @ExcelIgnore
    private Integer status;

    @Schema(description = "更新时间")
    @ExcelProperty(value = "更新时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime updateTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelIgnore
    private String remark;

}