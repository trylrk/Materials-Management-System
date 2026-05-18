package cn.iocoder.yudao.module.wms.controller.admin.projectout.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 项目出库审核 Request VO")
@Data
public class WmsProjectOutReviewReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "编号不能为空")
    private Long id;

    @Schema(description = "审核意见", example = "审核通过")
    private String reviewComment;

}
