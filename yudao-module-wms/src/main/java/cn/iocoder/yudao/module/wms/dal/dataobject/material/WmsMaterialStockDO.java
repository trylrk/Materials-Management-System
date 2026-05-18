package cn.iocoder.yudao.module.wms.dal.dataobject.material;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 材料库存 DO
 *
 * @author 华鼎物资管理
 */
@TableName("zn_wms_material_stock")
@KeySequence("zn_wms_material_stock_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WmsMaterialStockDO extends TenantBaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 材料ID
     */
    private Long materialId;
    /**
     * 库存数量
     */
    private BigDecimal stockQty;
    /**
     * 状态(0-禁用,1-启用)
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}

