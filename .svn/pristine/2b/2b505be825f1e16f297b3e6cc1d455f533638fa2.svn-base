package cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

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

    @Schema(description = "库存明细列表", example = "95.000")
    @Valid
    private List<WmsProductCheckItemStockDetailSaveReqVO> stockDetails;

    @Schema(description = "管理后台 - 产品盘点单明细库存明细 Request VO")
    @Data
    public static class WmsProductCheckItemStockDetailSaveReqVO {

        @Schema(description = "项目ID", example = "1")
        private Long projectId;

        @Schema(description = "项目名称", example = "项目A")
        private String projectName;

        @Schema(description = "库存数量", example = "100.000")
        private BigDecimal stockQty;

        @Schema(description = "实际数量", example = "95.000")
        private BigDecimal actualQty;

    }

}