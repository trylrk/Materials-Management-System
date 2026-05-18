package cn.iocoder.yudao.module.wms.controller.admin.productin.vo;

import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.item.WmsProductInItemSaveReqVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 产品入库单新增/修改 Request VO")
@Data
public class WmsProductInSaveReqVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "所属项目ID", example = "1")
    private Long projectId;

    @Schema(description = "入库类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "入库类型不能为空")
    private Integer inType;

    @Schema(description = "入库日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2024-01-01")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate inTime;

    @Schema(description = "备注", example = "这是备注")
    private String remark;

    @Schema(description = "入库明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    @NotEmpty(message = "入库明细不能为空")
    private List<WmsProductInItemSaveReqVO> items;

}
