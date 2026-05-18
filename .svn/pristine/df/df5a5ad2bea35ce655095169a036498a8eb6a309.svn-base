package cn.iocoder.yudao.module.wms.dal.dataobject.materialcheck;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 材料盘点单明细 DO
 *
 * @author Antigravity
 */
@TableName("zn_wms_material_check_item")
@KeySequence("zn_wms_material_check_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WmsMaterialCheckItemDO extends TenantBaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 盘点单ID
     */
    private Long checkId;
    /**
     * 材料ID
     */
    private Long materialId;
    /**
     * 账面库存
     */
    private BigDecimal bookQty;
    /**
     * 实际库存
     */
    private BigDecimal actualQty;
    /**
     * 差异(实际-账面)
     */
    private BigDecimal deltaQty;
    /**
     * 备注
     */
    private String remark;
    /**
     * 状态
     */
    private Integer status;

}
