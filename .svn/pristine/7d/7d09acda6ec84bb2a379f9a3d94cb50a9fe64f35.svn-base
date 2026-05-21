package cn.iocoder.yudao.module.wms.dal.dataobject.productcheck;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@TableName("zn_wms_product_check_item")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsProductCheckItemDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long checkId;

    private Long productId;

    private BigDecimal bookQty;

    private BigDecimal actualQty;

    private BigDecimal deltaQty;

    private String remark;

    private Integer status;

    private String stockDetails;

}
