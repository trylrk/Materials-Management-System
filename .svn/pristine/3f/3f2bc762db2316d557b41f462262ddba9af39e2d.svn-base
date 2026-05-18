package cn.iocoder.yudao.module.wms.controller.admin.materialout.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 材料出库明细新增/修改 Request VO")
@Data
public class MaterialOutItemSaveReqVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "材料ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "材料不能为空")
    private Long materialId;

    @Schema(description = "出库数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "10.5")
    @NotNull(message = "出库数量不能为空")
    @DecimalMin(value = "0.001", message = "出库数量必须大于0")
    private BigDecimal outQty;

    @Schema(description = "备注", example = "生产领用")
    private String remark;

}
