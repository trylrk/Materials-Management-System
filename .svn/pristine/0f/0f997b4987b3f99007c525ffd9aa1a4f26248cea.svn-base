package cn.iocoder.yudao.module.wms.controller.admin.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 产品BOM维护 Request VO")
@Data
public class WmsProductBomSaveReqVO {

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @Schema(description = "BOM明细列表")
    @NotEmpty(message = "BOM明细不能为空")
    private List<BomItem> items;

    @Schema(description = "BOM明细项")
    @Data
    public static class BomItem {
        @Schema(description = "明细ID(编辑时需要)", example = "1")
        private Long id;

        @Schema(description = "材料ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
        @NotNull(message = "材料ID不能为空")
        private Long materialId;

        @Schema(description = "材料单位ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        @NotNull(message = "材料单位不能为空")
        private Long unitId;

        @Schema(description = "单品用量", requiredMode = Schema.RequiredMode.REQUIRED, example = "2.5")
        @NotNull(message = "单品用量不能为空")
        private java.math.BigDecimal unitQty;

        @Schema(description = "备注", example = "选填")
        private String remark;
    }

}
