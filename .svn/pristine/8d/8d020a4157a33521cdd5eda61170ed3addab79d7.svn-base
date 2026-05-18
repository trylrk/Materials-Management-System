package cn.iocoder.yudao.module.wms.controller.admin.project.vo;

import cn.iocoder.yudao.framework.excel.core.convert.LocalDateTimeConverter;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 项目 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WmsProjectRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "项目名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "一期项目")
    @ExcelProperty("项目名称")
    private String name;

    @Schema(description = "项目编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "XM-001")
    @ExcelProperty("项目编号")
    private String code;

    @Schema(description = "负责人", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("负责人")
    private String managerName;

    @Schema(description = "负责人用户ID", example = "1")
    private Long managerId;

    @Schema(description = "联系电话", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800000000")
    @ExcelProperty("联系电话")
    private String managerPhone;

    @Schema(description = "项目状态（0 进行中，1 已结束）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @ExcelProperty("状态")
    private Integer projectStatus;

    @Schema(description = "开始时间")
    @ExcelProperty(value = "开始时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @ExcelProperty(value = "结束时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime endTime;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime createTime;

    @Schema(description = "创建人", example = "1")
    private String creator;

    @Schema(description = "创建人昵称", example = "芋道源码")
    @ExcelProperty("创建人")
    private String creatorName;

    @Schema(description = "更新人", example = "1")
    private String updater;

    @Schema(description = "更新人昵称", example = "芋道源码")
    @ExcelProperty("更新人")
    private String updaterName;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "更新时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime updateTime;

}

