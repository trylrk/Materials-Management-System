package cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo;

import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemSaveReqVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 产品盘点单新增/修改 Request VO")
@Data
public class WmsProductCheckSaveReqVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "盘点单号", example = "PD20240410001")
    private String checkNo;

    @Schema(description = "盘点日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2024-04-10 10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "盘点日期不能为空")
    private LocalDateTime checkDate;

    @Schema(description = "备注", example = "这是备注信息")
    private String remark;

    @Schema(description = "盘点明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    private List<WmsProductCheckItemSaveReqVO> items;
}
