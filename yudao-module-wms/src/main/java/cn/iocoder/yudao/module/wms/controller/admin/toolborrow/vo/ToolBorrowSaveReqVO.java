package cn.iocoder.yudao.module.wms.controller.admin.toolborrow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 工具借出归还新增/修改 Request VO")
@Data
public class ToolBorrowSaveReqVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "工具ID", example = "13552", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "工具不能为空")
    private Long toolId;

    @Schema(description = "工具名称", example = "电锤")
    private String toolName;

    @Schema(description = "借出数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "借出数量不能为空")
    private Integer borrowNum;

    @Schema(description = "所属项目ID", example = "1713")
    private Long projectId;

    @Schema(description = "借出时间")
    private LocalDateTime borrowTime;

    @Schema(description = "是否归还 0否 1是")
    private Integer returned;

    @Schema(description = "归还时间")
    private LocalDateTime returnTime;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}