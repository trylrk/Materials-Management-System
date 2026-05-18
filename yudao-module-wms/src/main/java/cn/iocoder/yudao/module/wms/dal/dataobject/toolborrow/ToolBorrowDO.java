package cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 工具借还主单 DO（zn_wms_tool_loan）
 */
@TableName("zn_wms_tool_loan")
@KeySequence("zn_wms_tool_loan_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolBorrowDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 借还单号 */
    private String loanNo;

    /** 项目ID */
    private Long projectId;

    /** 借出时间（DB: loan_time） */
    @TableField("loan_time")
    private LocalDateTime borrowTime;

    /** 全部归还时间 */
    private LocalDateTime returnTime;

    /** 业务状态(0草稿 1已确认 2已归还 3已作废) */
    private Integer bizStatus;

    private LocalDateTime confirmTime;

    private LocalDateTime cancelTime;

    private String cancelReason;

    private Integer status;

    private String remark;

    /** 以下为兼容旧接口字段，不落库 */
    @TableField(exist = false)
    private Long toolId;

    @TableField(exist = false)
    private String toolName;

    @TableField(exist = false)
    private String projectName;

    @TableField(exist = false)
    private Integer borrowNum;

    @TableField(exist = false)
    private Integer returned;

    @TableField(exist = false)
    private Long borrowerId;

    @TableField(exist = false)
    private String borrowerName;
}
