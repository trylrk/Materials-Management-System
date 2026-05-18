package cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo;

import cn.iocoder.yudao.framework.excel.core.convert.LocalDateTimeConverter;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemRespVO;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 产品盘点单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WmsProductCheckRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelIgnore
    private Long id;

    @Schema(description = "盘点单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "PD20240410001")
    @ExcelProperty("盘点单号")
    private String checkNo;

    @Schema(description = "盘点日期", example = "2024-04-10")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "盘点时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime checkDate;

    @Schema(description = "业务状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @ExcelProperty("状态")
    private String bizStatusName;

    @Schema(description = "业务状态值", example = "0")
    @ExcelIgnore
    private Integer bizStatus;

    @Schema(description = "所属项目ID", example = "1")
    @ExcelIgnore
    private Long projectId;

    @Schema(description = "所属项目名称", example = "项目A")
    @ExcelIgnore
    private String projectName;

    @Schema(description = "所属项目编号", example = "P001")
    @ExcelIgnore
    private String projectCode;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelIgnore
    private String statusName;

    @Schema(description = "状态值", example = "1")
    @ExcelIgnore
    private Integer status;

    @Schema(description = "确认时间", example = "2024-04-10 10:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelIgnore
    private LocalDateTime confirmTime;

    @Schema(description = "作废时间", example = "2024-04-10 11:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelIgnore
    private LocalDateTime cancelTime;

    @Schema(description = "作废原因", example = "盘点数据错误")
    @ExcelIgnore
    private String cancelReason;

    @Schema(description = "备注", example = "这是备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建人", example = "admin")
    @ExcelIgnore
    private String creator;

    @Schema(description = "创建人名称", example = "管理员")
    @ExcelProperty("创建人")
    private String creatorName;

    @Schema(description = "创建时间", example = "2024-04-10 09:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime createTime;

    @Schema(description = "更新人", example = "admin")
    @ExcelIgnore
    private String updater;

    @Schema(description = "更新人名称", example = "管理员")
    @ExcelIgnore
    private String updaterName;

    @Schema(description = "更新时间", example = "2024-04-10 09:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelIgnore
    private LocalDateTime updateTime;

    @Schema(description = "盘点明细列表")
    @ExcelIgnore
    private List<WmsProductCheckItemRespVO> items;

    @Schema(description = "产品名称列表", example = "水泥、钢材")
    @ExcelIgnore
    private String productNames;
}