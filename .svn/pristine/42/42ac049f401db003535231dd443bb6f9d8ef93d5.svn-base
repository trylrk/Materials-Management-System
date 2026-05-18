package cn.iocoder.yudao.module.wms.controller.admin.materialout.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 材料出库明细 Response VO")
@Data
public class MaterialOutItemRespVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "出库单ID", example = "10")
    private Long outId;

    @Schema(description = "材料ID", example = "100")
    private Long materialId;

    @Schema(description = "材料名称", example = "钢筋")
    private String materialName;

    @Schema(description = "规格1", example = "Φ12")
    private String materialSpec1;

    @Schema(description = "规格2", example = "HRB400")
    private String materialSpec2;

    @Schema(description = "规格3", example = "9m")
    private String materialSpec3;

    @Schema(description = "单位名称", example = "吨")
    private String materialUnitName;

    @Schema(description = "出库数量", example = "10.5")
    private BigDecimal outQty;

    @Schema(description = "备注", example = "生产领用")
    private String remark;

}
