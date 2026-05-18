package cn.iocoder.yudao.module.wms.dal.dataobject.productcheck;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@TableName("zn_wms_product_check")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsProductCheckDO extends TenantBaseDO {

    @TableId
    private Long id;

    private String checkNo;

    @TableField("check_date")
    private LocalDateTime checkDate;

    private Long projectId;

    private Integer bizStatus;

    @TableField("confirm_time")
    private LocalDateTime confirmTime;

    @TableField("cancel_time")
    private LocalDateTime cancelTime;

    private String cancelReason;

    private Integer status;

    private String remark;

}
