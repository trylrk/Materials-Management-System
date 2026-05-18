package cn.iocoder.yudao.module.wms.controller.admin.materialcheck.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 材料盘点保存 Request VO")
@Data
public class WmsMaterialCheckSaveReqVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "盘点单号", example = "MC20231001001")
    private String checkNo;

    @Schema(description = "盘点日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "盘点日期不能为空")
    private LocalDateTime checkDate;

    @Schema(description = "备注", example = "季度盘点")
    private String remark;

    @Schema(description = "盘点明细列表")
    @Valid
    private List<WmsMaterialCheckItemSaveReqVO> items;

}
