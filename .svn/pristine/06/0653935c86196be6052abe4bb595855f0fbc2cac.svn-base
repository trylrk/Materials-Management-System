package cn.iocoder.yudao.module.wms.controller.admin.projectout.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 项目出库明细 Response VO")
@Data
public class WmsProjectOutItemRespVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "出库单ID", example = "10")
    private Long outId;

    @Schema(description = "物资类型(product/material)", example = "product")
    private String itemType;

    @Schema(description = "物资ID", example = "100")
    private Long itemId;

    @Schema(description = "物资名称", example = "成品A")
    private String itemName;

    @Schema(description = "规格1", example = "100")
    private String itemSpec1;

    @Schema(description = "规格2", example = "200")
    private String itemSpec2;

    @Schema(description = "规格3", example = "300")
    private String itemSpec3;

    @Schema(description = "单位名称", example = "件")
    private String itemUnitName;

    @Schema(description = "出库数量", example = "10.500")
    private BigDecimal outQty;

    @Schema(description = "备注", example = "项目领用")
    private String remark;

}
