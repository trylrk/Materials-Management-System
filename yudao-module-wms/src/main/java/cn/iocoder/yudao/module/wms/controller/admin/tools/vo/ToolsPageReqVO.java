package cn.iocoder.yudao.module.wms.controller.admin.tools.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 工具分页 Request VO")
@Data
public class ToolsPageReqVO extends PageParam {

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

    @Schema(description = "备注", example = "你说的对")
    private String remark;

    @Schema(description = "工具图片", example = "https://www.iocoder.cn")
    private String picUrl;

    @Schema(description = "状态")
    private Integer status;

}