package cn.iocoder.yudao.module.wms.controller.admin.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 产品库存明细保存 Request VO")
@Data
public class WmsProductStockSaveReqVO {

    @Schema(description = "库存明细ID（编辑时传入，新增时为空）", example = "1")
    private Long id;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @Schema(description = "项目ID（0代表未分配）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @Schema(description = "库存数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "库存数量不能为空")
    @DecimalMin(value = "0", message = "库存数量必须大于等于0")
    private BigDecimal stockQty;

}
