package cn.iocoder.yudao.module.wms.dal.dataobject.material;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 材料 DO
 *
 * @author 华鼎物资管理
 */
@TableName("zn_wms_material")
@KeySequence("zn_wms_material_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等自增，可不填。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WmsMaterialDO extends TenantBaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 材料名称
     */
    private String name;
    /**
     * 材料类型(1-主材,2-辅材)
     */
    private Integer materialType;
    /**
     * 规格1
     */
    private String spec1;
    /**
     * 规格2
     */
    private String spec2;
    /**
     * 规格3
     */
    private String spec3;
    /**
     * 单位ID
     */
    private Long unitId;
    /**
     * 图片URL
     */
    private String imageUrl;
    /**
     * 状态(0-禁用,1-启用)
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}

