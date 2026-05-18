package cn.iocoder.yudao.module.wms.controller.admin.productin.vo.item;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 产品入库单明细 Response VO")
@Data
public class WmsProductInItemRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "入库单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long inId;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long productId;

    @Schema(description = "所属项目ID", example = "1")
    private Long projectId;

    @Schema(description = "所属项目名称", example = "项目A")
    private String projectName;

    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "水泥")
    private String productName;

    @Schema(description = "规格1", example = "P.O 42.5")
    private String spec1;

    @Schema(description = "规格2", example = "散装")
    private String spec2;

    @Schema(description = "规格3", example = "优等品")
    private String spec3;

    @Schema(description = "单位名称", example = "吨")
    private String unitName;

    @Schema(description = "入库数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private BigDecimal inQty;

    @Schema(description = "备注", example = "这是备注")
    private String remark;

}
