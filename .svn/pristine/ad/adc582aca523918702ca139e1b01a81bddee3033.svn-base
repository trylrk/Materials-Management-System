package cn.iocoder.yudao.module.wms.controller.admin.materialcheck.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 材料盘点明细 Response VO")
@Data
public class WmsMaterialCheckItemRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "盘点单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long checkId;

    @Schema(description = "材料ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Long materialId;

    @Schema(description = "材料名称(附加)", example = "钢筋")
    private String materialName;

    @Schema(description = "材料规格1(附加)", example = "Φ12")
    private String materialSpec1;

    @Schema(description = "材料规格2(附加)", example = "HRB400")
    private String materialSpec2;

    @Schema(description = "材料规格3(附加)", example = "9m")
    private String materialSpec3;

    @Schema(description = "材料单位(附加)", example = "吨")
    private String materialUnitName;

    @Schema(description = "账面库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.00")
    private BigDecimal bookQty;

    @Schema(description = "实际库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "98.50")
    private BigDecimal actualQty;

    @Schema(description = "差异(实际-账面)", requiredMode = Schema.RequiredMode.REQUIRED, example = "-1.50")
    private BigDecimal deltaQty;

    @Schema(description = "备注", example = "损耗")
    private String remark;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
