package cn.iocoder.yudao.module.wms.controller.admin.material.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 材料 Excel 导入 VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = false)
public class WmsMaterialImportExcelVO {

    @ExcelProperty("材料名称")
    private String name;

    @ExcelProperty("材料类型")
    private String materialType;

    @ExcelProperty("规格1")
    private String spec1;

    @ExcelProperty("规格2")
    private String spec2;

    @ExcelProperty("规格3")
    private String spec3;

    @ExcelProperty("单位名称")
    private String unitName;

    @ExcelProperty("初始库存")
    private BigDecimal stockQty;

    @ExcelProperty("备注")
    private String remark;

}
