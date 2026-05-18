package cn.iocoder.yudao.module.wms.service.reminder;

import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderDashboardRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderPageRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.reminder.WmsReminderDO;

/**
 * 提醒 Service 接口。
 */
public interface WmsReminderService {

    /**
     * 创建提醒。
     *
     * @param createReqVO 创建请求
     * @return 提醒编号
     */
    Long createReminder(WmsReminderSaveReqVO createReqVO);

    /**
     * 更新提醒。
     *
     * @param updateReqVO 更新请求
     */
    void updateReminder(WmsReminderSaveReqVO updateReqVO);

    /**
     * 删除提醒。
     *
     * @param id 提醒编号
     */
    void deleteReminder(Long id);

    /**
     * 获取提醒详情。
     *
     * @param id 提醒编号
     * @return 提醒详情
     */
    WmsReminderDO getReminder(Long id);

    /**
     * 分页查询提醒列表，同时返回统计数据。
     *
     * @param pageReqVO 分页请求
     * @return 分页结果
     */
    WmsReminderPageRespVO getReminderPage(WmsReminderPageReqVO pageReqVO);

    /**
     * 获取首页今日提醒数据。
     *
     * @return 今日提醒数据
     */
    WmsReminderDashboardRespVO getReminderDashboard();
}
