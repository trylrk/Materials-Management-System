package cn.iocoder.yudao.module.wms.controller.admin.reminder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Save request for reminder.
 */
@Schema(description = "Request VO")
@Data
public class WmsReminderSaveReqVO {

    @Schema(description = "ID", example = "1")
    private Long id;

    @Schema(description = "", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
    @NotBlank(message = "")
    @Size(max = 500, message = "")
    private String content;

    @Schema(description = "", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "")
    private LocalDateTime deadlineTime;

    @Schema(description = "", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    @NotNull(message = "")
    @Min(value = 0, message = "")
    private Integer advanceDays;

    @Schema(description = "", example = "")
    @Size(max = 500, message = "")
    private String remark;

}
