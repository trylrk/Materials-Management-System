package cn.iocoder.yudao.module.wms.dal.dataobject.product;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@TableName("zn_wms_product_stock")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsProductStockDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long productId;

    private Long projectId;

    private BigDecimal stockQty;

}
