package cn.iocoder.yudao.module.wms.service.stockrecord.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存流水创建 Request DTO
 *
 * @author Antigravity
 */
@Data
@Builder
public class WmsStockRecordCreateReqDTO {

    @Schema(description = "物资类型(product/material/tool)", requiredMode = Schema.RequiredMode.REQUIRED, example = "material")
    @NotNull(message = "物资类型不能为空")
    private String itemType;

    @Schema(description = "物资ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "物资ID不能为空")
    private Long itemId;

    @Schema(description = "项目ID", example = "1")
    private Long projectId;

    @Schema(description = "变更数量(正入负出)", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "变更数量不能为空")
    private BigDecimal changeQty;

    @Schema(description = "变更前数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "变更前数量不能为空")
    private BigDecimal beforeQty;

    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "MATERIAL_IN")
    @NotNull(message = "业务类型不能为空")
    private String bizType;

    @Schema(description = "业务主键", example = "1")
    private Long bizId;

    @Schema(description = "业务单号", example = "MI202401010001")
    private String bizNo;

    @Schema(description = "发生时间")
    private LocalDateTime occurTime;

    @Schema(description = "备注")
    private String remark;

}
