package cn.iocoder.yudao.module.wms.controller.admin.reminder.vo;

import cn.iocoder.yudao.framework.excel.core.convert.LocalDateTimeConverter;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Response for reminder.
 */
@Schema(description = "Response VO")
@Data
@ExcelIgnoreUnannotated
public class WmsReminderRespVO {

    @Schema( requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(" ")
    private Long id;

    @Schema(description = " ", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("")
    private String content;

    @Schema(description = "", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "", converter = LocalDateTimeConverter.class)
    private LocalDateTime deadlineTime;

    @Schema(description = "", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    @ExcelProperty("")
    private Integer advanceDays;

    @Schema(description = "提醒开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime remindStartTime;

    @Schema(description = "")
    @ExcelProperty("")
    private String remark;

    @Schema(description = "?", example = "1")
    private String creator;

    @Schema(description = "", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "", converter = LocalDateTimeConverter.class)
    private LocalDateTime createTime;

    @Schema(description = "", example = "1")
    private String updater;

    @Schema(description = "", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "", converter = LocalDateTimeConverter.class)
    private LocalDateTime updateTime;

}
