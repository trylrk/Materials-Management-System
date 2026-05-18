package cn.iocoder.yudao.module.wms.controller.admin.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 产品精简 Response VO")
@Data
public class WmsProductSimpleRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "水泥")
    private String name;

    @Schema(description = "规格1", example = "大型")
    private String spec1;

    @Schema(description = "规格2", example = "红色")
    private String spec2;

    @Schema(description = "规格3", example = "高")
    private String spec3;

    @Schema(description = "单位ID", example = "1")
    private Long unitId;

    @Schema(description = "单位名称", example = "个")
    private String unitName;

    @Schema(description = "库存数量", example = "100")
    private java.math.BigDecimal stockQty;

}
