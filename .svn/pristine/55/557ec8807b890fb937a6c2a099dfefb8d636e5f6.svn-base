package cn.iocoder.yudao.module.wms.controller.admin.productin.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 产品入库单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsProductInPageReqVO extends PageParam {

    @Schema(description = "入库单号", example = "IN202401010001")
    private String inNo;

    @Schema(description = "入库日期", example = "[2024-01-01 00:00:00, 2024-12-31 23:59:59]")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime[] inTime;

    @Schema(description = "入库类型", example = "1")
    private Integer inType;

    @Schema(description = "所属项目ID", example = "1")
    private Long projectId;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
