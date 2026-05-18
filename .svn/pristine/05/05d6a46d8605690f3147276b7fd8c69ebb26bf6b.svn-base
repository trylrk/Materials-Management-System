package cn.iocoder.yudao.module.wms.dal.dataobject.materialout;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 材料出库单主表 DO
 *
 * @author Antigravity
 */
@TableName("zn_wms_material_out")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WmsMaterialOutDO extends TenantBaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 出库单号
     */
    private String outNo;
    /**
     * 出库日期
     */
    private LocalDateTime outDate;
    /**
     * 出库方式(1-单独,2-按产品领料)
     */
    private Integer outMode;
    /**
     * 项目ID
     */
    private Long projectId;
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
