package cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 产品盘点单明细新增/修改 Request VO")
@Data
public class WmsProductCheckItemSaveReqVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "checkID", example = "1")
    private Long checkId;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "产品不能为空")
    private Long productId;

    @Schema(description = "账面库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.000")
    @NotNull(message = "账面库存不能为空")
    private BigDecimal bookQty;

    @Schema(description = "实际库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "95.000")
    @NotNull(message = "实际库存不能为空")
    private BigDecimal actualQty;

    @Schema(description = "差异(实际-账面)", example = "-5.000")
    private BigDecimal deltaQty;

    @Schema(description = "备注", example = "这是备注信息")
    private String remark;

}