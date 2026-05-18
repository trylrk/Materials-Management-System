package cn.iocoder.yudao.module.wms.dal.dataobject.unit;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@TableName("zn_wms_unit")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsUnitDO extends TenantBaseDO {

    @TableId
    private Long id;

    private String name;

    private String shortName;

    private Integer sort;

    private Integer status;

    private String remark;

}
