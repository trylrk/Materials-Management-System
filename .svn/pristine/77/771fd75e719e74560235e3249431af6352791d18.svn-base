package cn.iocoder.yudao.module.wms.controller.admin.productin.vo.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 产品入库单明细新增/修改 Request VO")
@Data
public class WmsProductInItemSaveReqVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "产品不能为空")
    private Long productId;

    @Schema(description = "所属项目ID", example = "1")
    private Long projectId;

    @Schema(description = "入库数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "入库数量不能为空")
    private BigDecimal inQty;

    @Schema(description = "备注", example = "这是备注")
    private String remark;

}
