package cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item;

import cn.iocoder.yudao.framework.excel.core.convert.LocalDateTimeConverter;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 产品盘点单明细 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WmsProductCheckItemRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "盘点单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelIgnore
    private Long checkId;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelIgnore
    private Long productId;

    @Schema(description = "产品名称", example = "水泥")
    @ExcelProperty("产品名称")
    private String productName;

    @Schema(description = "规格1", example = "红色")
    @ExcelProperty("规格1")
    private String spec1;

    @Schema(description = "规格2", example = "大号")
    @ExcelProperty("规格2")
    private String spec2;

    @Schema(description = "规格3", example = "优等品")
    @ExcelProperty("规格3")
    private String spec3;

    @Schema(description = "单位名称", example = "吨")
    @ExcelProperty("单位")
    private String unitName;

    @Schema(description = "账面库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.000")
    @ExcelProperty("账面库存")
    private BigDecimal bookQty;

    @Schema(description = "实际库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "95.000")
    @ExcelProperty("实际库存")
    private BigDecimal actualQty;

    @Schema(description = "差异(实际-账面)", example = "-5.000")
    @ExcelProperty("差异数量")
    private BigDecimal deltaQty;

    @Schema(description = "备注", example = "少了5件")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "状态", example = "1")
    @ExcelIgnore
    private Integer status;

    @Schema(description = "创建时间", example = "2024-04-10 09:00:00")
    @ExcelIgnore
    private LocalDateTime createTime;

    @Schema(description = "库存明细列表", example = "95.000")
    @ExcelIgnore
    private List<WmsProductCheckItemStockDetailRespVO> stockDetails;

    @Schema(description = "管理后台 - 产品盘点单明细库存明细 Response VO")
    @Data
    public static class WmsProductCheckItemStockDetailRespVO {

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
