package cn.iocoder.yudao.module.wms.dal.dataobject.materialin;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 材料入库单主表 DO
 *
 * @author Antigravity
 */
@TableName("zn_wms_material_in")
@KeySequence("zn_wms_material_in_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WmsMaterialInDO extends TenantBaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 入库单号
     */
    private String inNo;
    /**
     * 入库日期
     */
    private LocalDateTime inDate;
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
