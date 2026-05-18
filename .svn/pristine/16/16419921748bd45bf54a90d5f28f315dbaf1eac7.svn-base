package cn.iocoder.yudao.module.wms.controller.admin.product.vo;

import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.iocoder.yudao.framework.excel.core.convert.LocalDateTimeConverter;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.module.system.enums.DictTypeConstants.COMMON_STATUS;

@Schema(description = "管理后台 - 产品 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WmsProductRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelIgnore
    private Long id;

    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "水泥")
    @ExcelProperty("产品名称")
    private String name;

    @Schema(description = "规格合并", example = "P.O 42.5 * 散装 * 优等品")
    @ExcelProperty("规格")
    private String spec;

    @Schema(description = "单位ID", example = "1")
    @ExcelIgnore
    private Long unitId;

    @Schema(description = "单位名称", example = "吨")
    @ExcelProperty("单位")
    private String unitName;

    @Schema(description = "总库存")
    @ExcelProperty("总库存")
    private BigDecimal totalStock;

    @Schema(description = "未分配库存")
    @ExcelProperty("未分配库存")
    private BigDecimal unallocatedStock;

    @Schema(description = "项目库存(指定项目的库存)")
    @ExcelIgnore
    private BigDecimal projectStock;

    @Schema(description = "状态(0-禁用,1-启用)", example = "1")
    @ExcelProperty("状态")
    private String statusName;

    @Schema(description = "状态(0-禁用,1-启用)", example = "1")
    @ExcelIgnore
    private Integer status;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "更新时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime updateTime;

    @Schema(description = "规格1", example = "P.O 42.5")
    @ExcelIgnore
    private String spec1;

    @Schema(description = "规格2", example = "散装")
    @ExcelIgnore
    private String spec2;

    @Schema(description = "规格3", example = "优等品")
    @ExcelIgnore
    private String spec3;

    @Schema(description = "产品图片", example = "https://example.com/image.jpg")
    @ExcelIgnore
    private String picture;

    @Schema(description = "备注")
    @ExcelIgnore
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelIgnore
    private LocalDateTime createTime;

    @ExcelIgnore
    private String createTimeStr;

    @Schema(description = "创建人", example = "1")
    @ExcelIgnore
    private String creator;

    @Schema(description = "创建人昵称", example = "芋道源码")
    @ExcelIgnore
    private String creatorName;

    @Schema(description = "更新人", example = "1")
    @ExcelIgnore
    private String updater;

    @Schema(description = "更新人昵称", example = "芋道源码")
    @ExcelIgnore
    private String updaterName;

}