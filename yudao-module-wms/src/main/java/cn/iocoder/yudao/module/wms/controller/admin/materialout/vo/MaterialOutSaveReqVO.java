package cn.iocoder.yudao.module.wms.controller.admin.materialout.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 材料出库新增/修改 Request VO")
@Data
public class MaterialOutSaveReqVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "出库单号(后端自动生成)", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "OUT-2026-001")
    private String outNo;

    @Schema(description = "出库日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "出库日期不能为空")
    private LocalDateTime outDate;

    @Schema(description = "出库方式(1-单独,2-按产品领料)", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "出库方式不能为空")
    private Integer outMode;

    @Schema(description = "项目ID", example = "10")
    private Long projectId;

    @Schema(description = "备注", example = "按产品BOM领料")
    private String remark;

    @Schema(description = "出库明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "出库明细不能为空")
    @Valid
    private List<MaterialOutItemSaveReqVO> items;

}
