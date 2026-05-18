package cn.iocoder.yudao.module.wms.dal.dataobject.productout;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@TableName("zn_wms_product_out")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsProductOutDO extends TenantBaseDO {

    @TableId
    private Long id;

    private String outNo;

    private Long projectId;

    private String projectName;

    private String projectCode;

    private Integer outType;

    private Integer outStatus;

    private LocalDateTime applyTime;

    private String applyUser;

    private String auditUser;

    private LocalDateTime auditTime;

    private String auditRemark;

    private LocalDateTime outTime;

    private Integer status;

    private String remark;

}
