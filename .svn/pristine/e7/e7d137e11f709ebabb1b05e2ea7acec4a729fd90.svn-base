package cn.iocoder.yudao.module.wms.controller.admin.reminder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 首页今日提醒响应 VO。
 */
@Schema(description = "管理后台 - 首页今日提醒响应 VO")
@Data
public class WmsReminderDashboardRespVO {

    @Schema(description = "正在提醒中的数量")
    private Long remindingCount;

    @Schema(description = "用于首页轮换的提醒列表，最多 10 条")
    private List<WmsReminderRespVO> list;
}
