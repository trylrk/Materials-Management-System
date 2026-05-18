package cn.iocoder.yudao.module.wms.dal.dataobject.materialcheck;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 材料盘点单主表 DO
 *
 * @author Antigravity
 */
@TableName("zn_wms_material_check")
@KeySequence("zn_wms_material_check_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WmsMaterialCheckDO extends TenantBaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 盘点单号
     */
    private String checkNo;
    /**
     * 盘点日期
     */
    private LocalDateTime checkDate;
    /**
     * 业务状态(0-草稿,1-已确认,2-已作废)
     */
    private Integer bizStatus;
    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;
    /**
     * 作废时间
     */
    private LocalDateTime cancelTime;
    /**
     * 作废原因
     */
    private String cancelReason;
    /**
     * 状态(0-禁用,1-启用)
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}
