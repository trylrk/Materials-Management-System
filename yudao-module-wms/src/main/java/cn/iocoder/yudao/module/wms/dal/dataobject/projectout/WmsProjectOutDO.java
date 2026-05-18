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

import java.time.LocalDateTime;

@TableName("zn_wms_project_out")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WmsProjectOutDO extends TenantBaseDO {

    @TableId
    private Long id;

    private String outNo;

    private LocalDateTime outDate;

    private Long projectId;

    private Integer bizStatus;

    private Long reviewerId;

    private String reviewerName;

    private LocalDateTime reviewTime;

    private String reviewComment;

    private Integer status;

    private String remark;

}
