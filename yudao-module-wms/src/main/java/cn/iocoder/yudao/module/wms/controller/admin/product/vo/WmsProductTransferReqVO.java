package cn.iocoder.yudao.module.wms.controller.admin.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 产品库存分配 Request VO")
@Data
public class WmsProductTransferReqVO {

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @Schema(description = "目标项目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "目标项目ID不能为空")
    private Long targetProjectId;

    @Schema(description = "分配数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "50")
    @NotNull(message = "分配数量不能为空")
    @Positive(message = "分配数量必须大于0")
    private BigDecimal transferQty;

}
