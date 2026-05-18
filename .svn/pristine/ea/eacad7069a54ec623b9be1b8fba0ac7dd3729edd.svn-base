package cn.iocoder.yudao.module.wms.controller.admin.projectout.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 项目出库 Response VO")
@Data
public class WmsProjectOutRespVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "出库单号", example = "PO202604280001")
    private String outNo;

    @Schema(description = "出库日期")
    private LocalDateTime outDate;

    @Schema(description = "项目ID", example = "10")
    private Long projectId;

    @Schema(description = "项目名称", example = "滨江项目")
    private String projectName;

    @Schema(description = "项目编号", example = "XM-001")
    private String projectCode;

    @Schema(description = "业务状态(0-草稿,1-待审核,2-已审核,3-已驳回)", example = "1")
    private Integer bizStatus;

    @Schema(description = "审核人ID", example = "1")
    private Long reviewerId;

    @Schema(description = "审核人名称", example = "管理员")
    private String reviewerName;

    @Schema(description = "审核时间")
    private LocalDateTime reviewTime;

    @Schema(description = "审核意见", example = "审核通过")
    private String reviewComment;

    @Schema(description = "租户ID", example = "1")
    private Long tenantId;

    @Schema(description = "状态(0-禁用,1-启用)", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "项目领用")
    private String remark;

    @Schema(description = "创建人")
    private String creator;

    @Schema(description = "创建人名称")
    private String creatorName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新人")
    private String updater;

    @Schema(description = "更新人名称")
    private String updaterName;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "出库明细列表")
    private List<WmsProjectOutItemRespVO> items;

}
