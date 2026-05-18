package cn.iocoder.yudao.module.wms.controller.admin.tools.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 工具新增/修改 Request VO")
@Data
public class ToolsSaveReqVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "工具名称", example = "芋艿")
    private String toolName;

    @Schema(description = "自定义规格1")
    private String spec1;

    @Schema(description = "自定义规格2")
    private String spec2;

    @Schema(description = "自定义规格3")
    private String spec3;

    @Schema(description = "库存数量")
    private Integer stockNum;

    @Schema(description = "工具单位")
    private Long unitId;

    @Schema(description = "状态（0-禁用 1-启用）")
    private Integer status;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

    @Schema(description = "工具图片", example = "https://www.iocoder.cn")
    private String picUrl;

}