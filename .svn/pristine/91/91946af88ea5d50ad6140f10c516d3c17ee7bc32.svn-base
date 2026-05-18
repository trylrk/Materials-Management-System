package cn.iocoder.yudao.module.wms.dal.dataobject.materialout;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 材料出库单明细 DO
 *
 * @author Antigravity
 */
@TableName("zn_wms_material_out_item")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WmsMaterialOutItemDO extends TenantBaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 出库单ID
     */
    private Long outId;
    /**
     * 材料ID
     */
    private Long materialId;
    /**
     * 出库数量
     */
    private BigDecimal outQty;
    /**
     * 状态(0-禁用,1-启用)
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}
