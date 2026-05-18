package cn.iocoder.yudao.module.wms.controller.admin.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 材料精简 Response VO")
@Data
public class WmsMaterialSimpleRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "材料名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "钢筋")
    private String name;

    @Schema(description = "材料类型(1-主材,2-辅材)", example = "1")
    private Integer materialType;

    @Schema(description = "规格1", example = "HRB400")
    private String spec1;

    @Schema(description = "规格2", example = "Φ12")
    private String spec2;

    @Schema(description = "规格3", example = "9m")
    private String spec3;

    @Schema(description = "单位ID", example = "1")
    private Long unitId;

    @Schema(description = "单位名称", example = "吨")
    private String unitName;

    @Schema(description = "库存数量", example = "100.00")
    private java.math.BigDecimal stockQty;

}

