package cn.iocoder.yudao.module.wms.dal.dataobject.productin;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("zn_wms_product_in")
@Data
@EqualsAndHashCode(callSuper = true)
public class WmsProductInDO extends TenantBaseDO {

    @TableId
    private Long id;

    private String inNo;

    private Long projectId;

    private String projectName;

    private String projectCode;

    private Integer inType;

    private Integer status;

    private LocalDate inTime;

    private String applyUser;

    private String confirmUser;

    private LocalDateTime confirmTime;

    private String confirmRemark;

    private String remark;

}
