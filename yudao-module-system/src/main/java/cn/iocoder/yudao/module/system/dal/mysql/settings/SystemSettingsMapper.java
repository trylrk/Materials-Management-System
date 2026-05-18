package cn.iocoder.yudao.module.system.dal.mysql.settings;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.settings.SystemSettingsDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SystemSettingsMapper extends BaseMapperX<SystemSettingsDO> {

    default SystemSettingsDO selectDefault() {
        return selectById(1L);
    }

}
