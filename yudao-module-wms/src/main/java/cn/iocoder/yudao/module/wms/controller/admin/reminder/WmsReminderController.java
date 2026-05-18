package cn.iocoder.yudao.module.wms.controller.admin.reminder;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderDashboardRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderPageRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.reminder.WmsReminderDO;
import cn.iocoder.yudao.module.wms.service.reminder.WmsReminderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 提醒管理 Controller。
 */
@Tag(name = "管理后台 - 提醒管理")
@RestController
@RequestMapping("/wms/reminder")
@Validated
public class WmsReminderController {

    @Resource
    private WmsReminderService reminderService;

    @PostMapping("/create")
    @Operation(summary = "创建提醒")
//    @PreAuthorize("@ss.hasPermission('wms:reminder:create')")
    public CommonResult<Long> createReminder(@Valid @RequestBody WmsReminderSaveReqVO createReqVO) {
        return success(reminderService.createReminder(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新提醒")
//    @PreAuthorize("@ss.hasPermission('wms:reminder:update')")
    public CommonResult<Boolean> updateReminder(@Valid @RequestBody WmsReminderSaveReqVO updateReqVO) {
        reminderService.updateReminder(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除提醒")
    @Parameter(name = "id", description = "提醒编号", required = true, example = "1")
//    @PreAuthorize("@ss.hasPermission('wms:reminder:delete')")
    public CommonResult<Boolean> deleteReminder(@RequestParam("id") Long id) {
        reminderService.deleteReminder(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取提醒详情")
    @Parameter(name = "id", description = "提醒编号", required = true, example = "1")
//    @PreAuthorize("@ss.hasPermission('wms:reminder:query')")
    public CommonResult<WmsReminderRespVO> getReminder(@RequestParam("id") Long id) {
        WmsReminderDO reminder = reminderService.getReminder(id);
        return success(BeanUtils.toBean(reminder, WmsReminderRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询提醒列表")
//    @PreAuthorize("@ss.hasPermission('wms:reminder:query')")
    public CommonResult<WmsReminderPageRespVO> getReminderPage(@Valid WmsReminderPageReqVO pageReqVO) {
        return success(reminderService.getReminderPage(pageReqVO));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "获取首页今日提醒数据")
//    @PreAuthorize("@ss.hasPermission('wms:reminder:query')")
    public CommonResult<WmsReminderDashboardRespVO> getReminderDashboard() {
        return success(reminderService.getReminderDashboard());
    }
}
