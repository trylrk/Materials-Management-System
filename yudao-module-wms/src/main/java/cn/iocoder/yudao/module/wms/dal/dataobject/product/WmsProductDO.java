package cn.iocoder.yudao.module.wms.dal.dataobject.product;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@TableName("zn_wms_product")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsProductDO extends TenantBaseDO {

    @TableId
    private Long id;

    private String name;

    private Long unitId;

    private String spec1;

    private String spec2;

    private String spec3;

    private String picture;

    private BigDecimal totalStock;

    private Integer status;

    private String remark;

}
