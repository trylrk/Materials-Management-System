package cn.iocoder.yudao.module.wms.controller.admin.tools.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class ToolsImportVO {

    @ExcelProperty(value = "工具名称", index = 0)
    private String toolName;

    @ExcelProperty(value = "规格1", index = 1)
    private String spec1;

    @ExcelProperty(value = "规格2", index = 2)
    private String spec2;

    @ExcelProperty(value = "规格3", index = 3)
    private String spec3;

    @ExcelProperty(value = "库存数量", index = 4)
    private Integer stockNum;

    @ExcelProperty(value = "单位", index = 5)
    private String unitName;

    @ExcelProperty(value = "备注", index = 6)
    private String remark;
}
