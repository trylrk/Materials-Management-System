package cn.iocoder.yudao.module.wms.dal.dataobject.productout;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@TableName("zn_wms_product_out_item")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsProductOutItemDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long outId;

    private Long productId;

    private String productName;

    private String productSpec;

    private String unitName;

    private BigDecimal bookQty;

    private BigDecimal applyQty;

    private BigDecimal outQty;

    private String remark;

}
