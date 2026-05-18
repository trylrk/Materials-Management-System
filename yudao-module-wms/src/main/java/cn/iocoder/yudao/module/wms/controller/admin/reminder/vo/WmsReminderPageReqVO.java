package cn.iocoder.yudao.module.wms.controller.admin.reminder.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * Page request for reminder.
 */
@Schema(description = " Request VO")
@Data
public class WmsReminderPageReqVO extends PageParam {

    @Schema(example = "文本")
    private String content;

    @Schema( example = "[2026-04-01 00:00:00,2026-04-30 23:59:59]")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] deadlineTime;

    @Schema( example = "[2026-04-01 00:00:00,2026-04-30 23:59:59]")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime ;

}
