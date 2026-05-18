package cn.iocoder.yudao.module.wms.dal.dataobject.stockrecord;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存流水 DO
 *
 * @author Antigravity
 */
@TableName("zn_wms_stock_record")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WmsStockRecordDO extends TenantBaseDO {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 物资类型(product/material/tool)
     */
    private String itemType;
    /**
     * 物资ID
     */
    private Long itemId;
    /**
     * 项目ID(产品使用;0表示未分配/非项目维度)
     */
    private Long projectId;
    /**
     * 变更数量(正入负出)
     */
    private BigDecimal changeQty;
    /**
     * 变更前数量
     */
    private BigDecimal beforeQty;
    /**
     * 变更后数量
     */
    private BigDecimal afterQty;
    /**
     * 业务类型
     */
    private String bizType;
    /**
     * 业务ID
     */
    private Long bizId;
    /**
     * 业务单号
     */
    private String bizNo;
    /**
     * 发生时间
     */
    private LocalDateTime occurTime;
    /**
     * 备注
     */
    private String remark;
    /**
     * 状态(0-禁用,1-启用)
     */
    private Integer status;

}
