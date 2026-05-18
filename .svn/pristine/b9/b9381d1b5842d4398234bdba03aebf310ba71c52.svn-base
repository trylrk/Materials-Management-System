package cn.iocoder.yudao.module.wms.controller.admin.reminder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 提醒分页响应 VO。
 */
@Schema(description = "管理后台 - 提醒分页响应 VO")
@Data
public class WmsReminderPageRespVO {

    @Schema(description = "提醒列表")
    private List<WmsReminderRespVO> list;

    @Schema(description = "全部提醒数")
    private Long total;

    @Schema(description = "未完成提醒数")
    private Long unfinishedCount;

    @Schema(description = "已完成提醒数")
    private Long completedCount;
}
