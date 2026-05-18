package cn.iocoder.yudao.module.wms.dal.dataobject.tools;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 工具库存 DO（zn_wms_tool_stock）
 */
@TableName("zn_wms_tool_stock")
@KeySequence("zn_wms_tool_stock_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolStockDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long toolId;

    private BigDecimal stockQty;

    private Integer status;

    private String remark;
}
