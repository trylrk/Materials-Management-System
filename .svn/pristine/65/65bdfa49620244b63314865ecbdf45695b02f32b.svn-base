package cn.iocoder.yudao.module.wms.controller.admin.material.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 材料 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WmsMaterialRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "材料名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "钢筋")
    @ExcelProperty("材料名称")
    private String name;

    @Schema(description = "材料类型(1-主材,2-辅材)", example = "1")
    @ExcelProperty("材料类型")
    private Integer materialType;

    @Schema(description = "材料类型名称", example = "主材")
    @ExcelProperty("类型")
    private String materialTypeName;

    @Schema(description = "规格1", example = "HRB400")
    @ExcelProperty("规格1")
    private String spec1;

    @Schema(description = "规格2", example = "Φ12")
    @ExcelProperty("规格2")
    private String spec2;

    @Schema(description = "规格3", example = "9m")
    @ExcelProperty("规格3")
    private String spec3;

    @Schema(description = "单位ID", example = "1")
    private Long unitId;

    @Schema(description = "单位名称", example = "吨")
    @ExcelProperty("单位")
    private String unitName;

    @Schema(description = "图片URL", example = "https://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "库存数量")
    @ExcelProperty("库存数量")
    private BigDecimal stockQty;

    @Schema(description = "状态(0-禁用,1-启用)", example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelIgnore
    private LocalDateTime createTime;

    @ExcelProperty("创建时间")
    private String createTimeStr;

    @Schema(description = "创建人", example = "1")
    private String creator;

    @Schema(description = "创建人昵称", example = "管理员")
    @ExcelProperty("创建人")
    private String creatorName;

    @Schema(description = "更新人", example = "1")
    private String updater;

    @Schema(description = "更新人昵称", example = "管理员")
    @ExcelProperty("更新人")
    private String updaterName;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelIgnore
    private LocalDateTime updateTime;

    @ExcelProperty("更新时间")
    private String updateTimeStr;

}

