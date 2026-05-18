package cn.iocoder.yudao.module.wms.dal.dataobject.productin;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@TableName("zn_wms_product_in_item")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsProductInItemDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long inId;

    private Long productId;

    private Long projectId;

    private String productName;

    private String spec1;

    private String spec2;

    private String spec3;

    private String unitName;

    private BigDecimal inQty;

    private String remark;

}
