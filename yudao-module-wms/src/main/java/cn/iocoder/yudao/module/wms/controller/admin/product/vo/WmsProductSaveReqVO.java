package cn.iocoder.yudao.module.wms.controller.admin.product.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - 产品新增/修改 Request VO")
@Data
public class WmsProductSaveReqVO {

    @Schema(description = "主键", example = "1024")
    private Long id;

    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "水泥")
    @NotBlank(message = "产品名称不能为空")
    private String name;

    @Schema(description = "单位ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "单位不能为空")
    private Long unitId;

    @Schema(description = "规格1", example = "P.O 42.5")
    private String spec1;

    @Schema(description = "规格2", example = "散装")
    private String spec2;

    @Schema(description = "规格3", example = "优等品")
    private String spec3;

    @Schema(description = "产品图片", example = "https://example.com/image.jpg")
    private String picture;

    @Schema(description = "备注", example = "选填")
    private String remark;

    @Schema(description = "初始库存数量", example = "100")
    private BigDecimal stockQty;

    @Schema(description = "初始库存分配列表 [{projectId: 1, stockQty: 50}]")
    private List<StockAllocation> stockAllocations;

    @Data
    public static class StockAllocation {
        @Schema(description = "项目ID", example = "1")
        private Long projectId;
        @Schema(description = "分配数量", example = "50")
        private BigDecimal stockQty;
    }

}
