package cn.iocoder.yudao.module.wms.controller.admin.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 产品库存明细 Response VO")
@Data
public class ProductStockRespVO {

    @Schema(description = "库存明细ID", example = "1")
    private Long id;

    @Schema(description = "产品ID", example = "1")
    private Long productId;

    @Schema(description = "项目ID", example = "0")
    private Long projectId;

    @Schema(description = "项目名称", example = "未分配")
    private String projectName;

    @Schema(description = "库存数量", example = "100")
    private BigDecimal stockQty;

}
