package cn.iocoder.yudao.module.wms.dal.dataobject.materialin;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 材料入库单明细 DO
 *
 * @author Antigravity
 */
@TableName("zn_wms_material_in_item")
@KeySequence("zn_wms_material_in_item_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WmsMaterialInItemDO extends TenantBaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 入库单ID
     */
    private Long inId;
    /**
     * 材料ID
     */
    private Long materialId;
    /**
     * 入库数量
     */
    private BigDecimal inQty;
    /**
     * 备注
     */
    private String remark;
    /**
     * 状态(0-禁用,1-启用)
     */
    private Integer status;

}
