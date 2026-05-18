package cn.iocoder.yudao.module.wms.controller.admin.productin.vo;

import cn.iocoder.yudao.framework.excel.core.convert.LocalDateTimeConverter;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.item.WmsProductInItemRespVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 产品入库单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WmsProductInRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelIgnore
    private Long id;

    @Schema(description = "入库单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "IN202401010001")
    @ExcelProperty("入库单号")
    private String inNo;

    @Schema(description = "入库日期", example = "2024-01-01")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @ExcelIgnore
    private LocalDate inTime;

    @Schema(description = "入库日期格式化", example = "2024-01-01")
    @ExcelProperty("入库日期")
    private String inTimeStr;

    @Schema(description = "入库类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("入库类型")
    private String inTypeName;

    @Schema(description = "入库类型值", example = "1")
    @ExcelIgnore
    private Integer inType;

    @Schema(description = "所属项目ID", example = "1")
    @ExcelIgnore
    private Long projectId;

    @Schema(description = "所属项目名称", example = "项目A")
    @ExcelProperty("所属项目")
    private String projectName;

    @Schema(description = "所属项目编号", example = "P001")
    @ExcelIgnore
    private String projectCode;

    @Schema(description = "入库明细商品名称拼接", example = "水泥、钢筋、沙子")
    @ExcelProperty("入库明细")
    private String productNames;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @ExcelProperty("状态")
    private String statusName;

    @Schema(description = "状态值", example = "0")
    @ExcelIgnore
    private Integer status;

    @Schema(description = "创建时间", example = "2024-01-01 09:00:00")
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime createTime;

    @Schema(description = "申请人", example = "张三")
    @ExcelIgnore
    private String applyUser;

    @Schema(description = "确认人", example = "李四")
    @ExcelIgnore
    private String confirmUser;

    @Schema(description = "确认时间", example = "2024-01-01 10:00:00")
    @ExcelIgnore
    private LocalDateTime confirmTime;

    @Schema(description = "确认备注", example = "确认通过")
    @ExcelIgnore
    private String confirmRemark;

    @Schema(description = "备注", example = "这是备注")
    @ExcelIgnore
    private String remark;

    @Schema(description = "入库明细列表")
    @ExcelIgnore
    private List<WmsProductInItemRespVO> items;

}