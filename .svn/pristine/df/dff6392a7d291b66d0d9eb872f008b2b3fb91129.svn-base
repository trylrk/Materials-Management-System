package cn.iocoder.yudao.module.wms.controller.admin.projectout.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 项目出库明细新增/修改 Request VO")
@Data
public class WmsProjectOutItemSaveReqVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "物资类型(product/material)", requiredMode = Schema.RequiredMode.REQUIRED, example = "product")
    @NotBlank(message = "物资类型不能为空")
    private String itemType;

    @Schema(description = "物资ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "物资不能为空")
    private Long itemId;

    @Schema(description = "出库数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "10.500")
    @NotNull(message = "出库数量不能为空")
    @DecimalMin(value = "0.001", message = "出库数量必须大于 0")
    private BigDecimal outQty;

    @Schema(description = "备注", example = "项目领用")
    private String remark;

}
