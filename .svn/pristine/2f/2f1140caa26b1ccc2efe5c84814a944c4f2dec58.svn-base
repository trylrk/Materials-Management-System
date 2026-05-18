package cn.iocoder.yudao.module.wms.dal.dataobject.reminder;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Reminder data object.
 */
@TableName("zn_wms_reminder")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsReminderDO extends TenantBaseDO {

    /**
     * Primary key.
     */
    @TableId
    private Long id;

    /**
     * Reminder content.
     */
    private String content;

    /**
     * Deadline time.
     */
    private LocalDateTime deadlineTime;

    /**
     * Days in advance to start reminding.
     */
    private Integer advanceDays;

    /**
     * Remark.
     */
    private String remark;

}
