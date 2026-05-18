package cn.iocoder.yudao.module.wms.controller.admin.materialout.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 材料出库 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MaterialOutRespVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "出库单号", example = "OUT20260417001")
    @ExcelProperty("出库单号")
    private String outNo;

    @Schema(description = "出库日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime outDate;

    @Schema(description = "出库日期")
    @ExcelProperty("出库日期")
    private String outDateStr;

    @Schema(description = "出库方式(1-单独,2-按产品领料)", example = "1")
    @ExcelProperty("出库方式")
    private Integer outMode;

    @Schema(description = "项目ID", example = "10")
    private Long projectId;

    @Schema(description = "项目名称", example = "华鼎滨江项目")
    @ExcelProperty("项目名称")
    private String projectName;

    @Schema(description = "业务状态(0-草稿,1-已确认,2-已作废)", example = "0")
    @ExcelProperty("业务状态")
    private Integer bizStatus;

    @Schema(description = "状态(0-禁用,1-启用)", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "正常出库")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private String createTimeStr;

    @Schema(description = "创建人ID")
    private String creator;

    @Schema(description = "创建人名称")
    @ExcelProperty("创建人")
    private String creatorName;

    @Schema(description = "更新人ID")
    private String updater;

    @Schema(description = "更新人名称")
    private String updaterName;

    @Schema(description = "出库明细列表")
    private List<MaterialOutItemRespVO> items;

}
