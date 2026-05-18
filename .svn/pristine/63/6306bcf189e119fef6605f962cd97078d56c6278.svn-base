package cn.iocoder.yudao.module.system.dal.dataobject.settings;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@TableName(value = "system_settings", autoResultMap = true)
@KeySequence("system_settings_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@TenantIgnore
public class SystemSettingsDO extends BaseDO {

    @TableId
    private Long id;

    private String systemName;

    private String logoUrl;

    private String loginBoxImgUrl;

    private String loginBgImgUrl;

}
