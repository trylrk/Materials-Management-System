package cn.iocoder.yudao.module.wms.dal.dataobject.projectout;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

@TableName("zn_wms_project_out_item")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WmsProjectOutItemDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long outId;

    private String itemType;

    private Long itemId;

    private BigDecimal outQty;

    private String remark;

    private Integer status;

}
