package cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 产品盘点单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsProductCheckPageReqVO extends PageParam {

    @Schema(description = "盘点单号", example = "PD20240410001")
    private String checkNo;

    @Schema(description = "盘点日期", example = "[2024-01-01 00:00:00, 2024-12-31 23:59:59]")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime[] checkDate;

    @Schema(description = "所属项目ID", example = "1")
    private Long projectId;

    @Schema(description = "业务状态", example = "0")
    private Integer bizStatus;

    @Schema(description = "状态", example = "1")
    private Integer status;

}
