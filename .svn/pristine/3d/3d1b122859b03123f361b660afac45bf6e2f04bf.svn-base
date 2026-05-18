package cn.iocoder.yudao.module.wms.controller.admin.project.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 项目新增/修改 Request VO")
@Data
public class WmsProjectSaveReqVO {

    @Schema(description = "主键", example = "1024")
    private Long id;

    @Schema(description = "项目名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "一期项目")
    @NotBlank(message = "项目名称不能为空")
    private String name;

    @Schema(description = "项目编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "XM-001")
    @NotBlank(message = "项目编号不能为空")
    private String code;

    @Schema(description = "项目负责人", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotBlank(message = "项目负责人不能为空")
    private String managerName;

    @Schema(description = "负责人用户ID", example = "1")
    private Long managerId;

    @Schema(description = "联系电话", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800000000")
    @NotBlank(message = "联系电话不能为空")
    private String managerPhone;

    @Schema(description = "项目状态（0 进行中，1 已结束）", example = "0")
    private Integer projectStatus;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "备注", example = "选填")
    private String remark;

}

