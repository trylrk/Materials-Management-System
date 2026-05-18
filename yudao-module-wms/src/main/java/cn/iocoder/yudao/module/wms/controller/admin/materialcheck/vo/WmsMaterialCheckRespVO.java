package cn.iocoder.yudao.module.wms.controller.admin.materialcheck.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 材料盘点 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WmsMaterialCheckRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "盘点单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "MC20231001001")
    @ExcelProperty("盘点单号")
    private String checkNo;

    @Schema(description = "盘点日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime checkDate;

    @ExcelProperty("盘点日期")
    private String checkDateStr;

    @Schema(description = "业务状态(0-草稿,1-已确认,2-已作废)", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @ExcelProperty("业务状态")
    private Integer bizStatus;

    @Schema(description = "确认时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime confirmTime;

    @Schema(description = "作废时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime cancelTime;

    @Schema(description = "作废原因", example = "单据错误")
    private String cancelReason;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "备注", example = "例行盘点")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建人")
    private String creator;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @ExcelProperty("创建时间")
    private String createTimeStr;

    @Schema(description = "更新人")
    private String updater;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人名称")
    @ExcelProperty("创建人")
    private String creatorName;

    @Schema(description = "更新人名称")
    private String updaterName;

    @Schema(description = "盘点明细列表")
    private List<WmsMaterialCheckItemRespVO> items;

}
