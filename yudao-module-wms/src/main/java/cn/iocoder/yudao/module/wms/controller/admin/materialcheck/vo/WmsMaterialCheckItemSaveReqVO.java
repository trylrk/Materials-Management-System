package cn.iocoder.yudao.module.wms.controller.admin.materialcheck.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 材料盘点明细保存 Request VO")
@Data
public class WmsMaterialCheckItemSaveReqVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "材料ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "材料ID不能为空")
    private Long materialId;

    @Schema(description = "账面库存", example = "100.00")
    private BigDecimal bookQty;

    @Schema(description = "实际库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "98.50")
    @NotNull(message = "实际库存不能为空")
    private BigDecimal actualQty;

    @Schema(description = "备注", example = "损耗")
    private String remark;

}
