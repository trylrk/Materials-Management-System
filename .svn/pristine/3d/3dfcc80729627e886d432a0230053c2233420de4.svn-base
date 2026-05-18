package cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 工具借还明细 DO（zn_wms_tool_loan_item）
 */
@TableName("zn_wms_tool_loan_item")
@KeySequence("zn_wms_tool_loan_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolLoanItemDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long loanId;

    private Long toolId;

    private BigDecimal loanQty;

    private BigDecimal returnQty;

    private Integer status;

    private String remark;
}
