package cn.iocoder.yudao.module.system.service.settings;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.settings.vo.SystemSettingsSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.settings.SystemSettingsDO;
import cn.iocoder.yudao.module.system.dal.mysql.settings.SystemSettingsMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class SystemSettingsServiceImpl implements SystemSettingsService {

    private static final Long DEFAULT_ID = 1L;

    @Resource
    private SystemSettingsMapper systemSettingsMapper;

    @Override
    public SystemSettingsDO getSystemSettings() {
        SystemSettingsDO config = systemSettingsMapper.selectDefault();
        if (config != null) {
            return config;
        }
        SystemSettingsDO result = new SystemSettingsDO();
        result.setId(DEFAULT_ID);
        result.setSystemName("");
        result.setLogoUrl("");
        result.setLoginBoxImgUrl("");
        result.setLoginBgImgUrl("");
        return result;
    }

    @Override
    public void updateSystemSettings(SystemSettingsSaveReqVO reqVO) {
        SystemSettingsDO updateObj = BeanUtils.toBean(reqVO, SystemSettingsDO.class);
        updateObj.setId(DEFAULT_ID);
        updateObj.setSystemName(StrUtil.nullToDefault(updateObj.getSystemName(), ""));
        updateObj.setLogoUrl(StrUtil.nullToDefault(updateObj.getLogoUrl(), ""));
        updateObj.setLoginBoxImgUrl(StrUtil.nullToDefault(updateObj.getLoginBoxImgUrl(), ""));
        updateObj.setLoginBgImgUrl(StrUtil.nullToDefault(updateObj.getLoginBgImgUrl(), ""));
        if (systemSettingsMapper.selectById(DEFAULT_ID) == null) {
            systemSettingsMapper.insert(updateObj);
            return;
        }
        systemSettingsMapper.updateById(updateObj);
    }

}
