package cn.iocoder.yudao.module.system.controller.admin.settings;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.settings.vo.SystemSettingsRespVO;
import cn.iocoder.yudao.module.system.controller.admin.settings.vo.SystemSettingsSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.settings.SystemSettingsDO;
import cn.iocoder.yudao.module.system.service.settings.SystemSettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 系统设置")
@RestController
@RequestMapping("/system/settings")
@Validated
public class SystemSettingsController {

    @Resource
    private SystemSettingsService systemSettingsService;

    @GetMapping("/get")
    @Operation(summary = "获得系统设置")
    @PermitAll
    public CommonResult<SystemSettingsRespVO> getSystemSettings() {
        SystemSettingsDO config = systemSettingsService.getSystemSettings();
        return success(BeanUtils.toBean(config, SystemSettingsRespVO.class));
    }

    @PutMapping("/update")
    @Operation(summary = "更新系统设置")
    @PreAuthorize("@ss.hasPermission('system:settings:update')")
    public CommonResult<Boolean> updateSystemSettings(@Valid @RequestBody SystemSettingsSaveReqVO reqVO) {
        systemSettingsService.updateSystemSettings(reqVO);
        return success(Boolean.TRUE);
    }

}
