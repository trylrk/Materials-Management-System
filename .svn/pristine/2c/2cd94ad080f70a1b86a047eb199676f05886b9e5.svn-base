package cn.iocoder.yudao.module.wms.controller.admin.unit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 单位新增/修改 Request VO")
@Data
public class WmsUnitSaveReqVO {

    @Schema(description = "主键", example = "1024")
    private Long id;

    @Schema(description = "单位名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "箱")
    @NotBlank(message = "单位名称不能为空")
    private String name;

    @Schema(description = "单位简称", example = "箱")
    private String shortName;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "用于产品/材料/工具单位")
    private String remark;

}
