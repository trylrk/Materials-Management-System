package cn.iocoder.yudao.module.wms.controller.admin.unit.vo;

import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.iocoder.yudao.framework.excel.core.convert.LocalDateTimeConverter;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.module.system.enums.DictTypeConstants.COMMON_STATUS;

@Schema(description = "管理后台 - 单位 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WmsUnitRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelIgnore
    private Long id;

    @Schema(description = "单位名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "箱")
    @ExcelProperty("单位名称")
    private String name;

    @Schema(description = "单位简称", example = "箱")
    @ExcelProperty("单位简称")
    private String shortName;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @ExcelIgnore
    private Integer sort;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat(COMMON_STATUS)
    private Integer status;

    @Schema(description = "备注", example = "用于产品/材料/工具单位")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建人", example = "1")
    private String creator;

    @Schema(description = "创建人昵称", example = "芋道源码")
    @ExcelProperty("创建人")
    private String creatorName;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime createTime;

    @Schema(description = "更新人", example = "1")
    private String updater;

    @Schema(description = "更新人昵称", example = "芋道源码")
    @ExcelProperty("更新人")
    private String updaterName;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "更新时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime updateTime;

}
