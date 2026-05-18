package cn.iocoder.yudao.module.wms.controller.admin.materialin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 材料入库明细 Response VO")
@Data
public class MaterialInItemRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "入库单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long inId;

    @Schema(description = "材料ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private Long materialId;

    @Schema(description = "材料名称(附加字段)", example = "钢管")
    private String materialName;

    @Schema(description = "材料规格(附加字段)", example = "100*100")
    private String materialSpec1;

    @Schema(description = "材料规格(附加字段)", example = "100*100")
    private String materialSpec2;

    @Schema(description = "材料规格(附加字段)", example = "100*100")
    private String materialSpec3;

    @Schema(description = "材料单位(附加字段)", example = "米")
    private String materialUnitName;

    @Schema(description = "入库数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.5")
    private BigDecimal inQty;

    @Schema(description = "备注", example = "正常入库")
    private String remark;

    @Schema(description = "状态(0-禁用,1-启用)", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
