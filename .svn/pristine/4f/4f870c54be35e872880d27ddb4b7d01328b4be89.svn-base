package cn.iocoder.yudao.module.wms.controller.admin.product.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 产品BOM Response VO")
@Data
@ExcelIgnoreUnannotated
public class WmsProductBomRespVO {

    @Schema(description = "BOM明细ID", example = "1")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "产品ID", example = "1")
    private Long productId;

    @Schema(description = "材料ID", example = "10")
    private Long materialId;

    @Schema(description = "材料名称", example = "水泥")
    @ExcelProperty("材料名称")
    private String materialName;

    @Schema(description = "材料单位ID", example = "1")
    private Long unitId;

    @Schema(description = "材料单位名称", example = "吨")
    @ExcelProperty("单位")
    private String unitName;

    @Schema(description = "单品用量", example = "2.5")
    @ExcelProperty("单品用量")
    private BigDecimal unitQty;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

}
