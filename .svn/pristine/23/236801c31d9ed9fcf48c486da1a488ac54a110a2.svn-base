package cn.iocoder.yudao.module.wms.controller.admin.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 材料新增/修改 Request VO")
@Data
public class WmsMaterialSaveReqVO {

    @Schema(description = "主键", example = "1024")
    private Long id;

    @Schema(description = "材料名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "涂料")
    @NotBlank(message = "材料名称不能为空")
    private String name;

    @Schema(description = "材料类型(1-主材,2-辅材)", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "材料类型不能为空")
    private Integer materialType;

    @Schema(description = "规格1", example = "自流平")
    private String spec1;

    @Schema(description = "规格2", example = "灰色")
    private String spec2;

    @Schema(description = "规格3", example = "25kg/桶")
    private String spec3;

    @Schema(description = "单位ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "单位不能为空")
    private Long unitId;

    @Schema(description = "图片URL", example = "https://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "状态(0-禁用,1-启用)", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "选填")
    private String remark;

    @Schema(description = "初始库存数量", example = "100")
    private BigDecimal stockQty;

}

