package cn.iocoder.yudao.module.wms.dal.dataobject.tools;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 工具 DO（对应 zn_wms_tool）
 */
@TableName("zn_wms_tool")
@KeySequence("zn_wms_tool_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolsDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 工具名称（DB: name） */
    @TableField("name")
    private String toolName;

    private String spec1;

    private String spec2;

    private String spec3;

    /** 单位 ID（DB: unit_id） */
    @TableField("unit_id")
    private Long unitId;

    /** 图片（DB: image_url） */
    @TableField("image_url")
    private String picUrl;

    private Integer status;

    private String remark;

    /** 以下为兼容前端返回字段，不落库 */
    @TableField(exist = false)
    private Integer stockNum;

    @TableField(exist = false)
    private Integer borrowedNum;

    @TableField(exist = false)
    private String unit;
}
