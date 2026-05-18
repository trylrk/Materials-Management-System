package cn.iocoder.yudao.module.wms.service.reminder;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderDashboardRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderPageRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.reminder.WmsReminderDO;
import cn.iocoder.yudao.module.wms.dal.mysql.reminder.WmsReminderMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.REMINDER_ADVANCE_DAYS_INVALID;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.REMINDER_NOT_EXISTS;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.REMINDER_REMIND_START_TIME_INVALID;

/**
 * 提醒 Service 实现类。
 */
@Service
public class WmsReminderServiceImpl implements WmsReminderService {

    @Resource
    private WmsReminderMapper reminderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReminder(WmsReminderSaveReqVO createReqVO) {
        validateReminderData(createReqVO.getDeadlineTime(), createReqVO.getAdvanceDays());

        WmsReminderDO reminder = BeanUtils.toBean(createReqVO, WmsReminderDO.class);
        reminderMapper.insert(reminder);
        return reminder.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReminder(WmsReminderSaveReqVO updateReqVO) {
        validateReminderExists(updateReqVO.getId());
        validateReminderData(updateReqVO.getDeadlineTime(), updateReqVO.getAdvanceDays());

        WmsReminderDO updateObj = BeanUtils.toBean(updateReqVO, WmsReminderDO.class);
        reminderMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReminder(Long id) {
        validateReminderExists(id);
        reminderMapper.deleteById(id);
    }

    @Override
    public WmsReminderDO getReminder(Long id) {
        cleanExpiredReminders();
        return validateReminderExists(id);
    }

    @Override
    public WmsReminderPageRespVO getReminderPage(WmsReminderPageReqVO pageReqVO) {
        cleanExpiredReminders();
        String creator = getLoginUserCreator();
        if (creator == null) {
            return emptyPageRespVO();
        }

        PageResult<WmsReminderDO> pageResult = reminderMapper.selectPage(pageReqVO, creator);
        long unfinishedCount = pageResult.getTotal();
        long completedCount = getCompletedCount(creator);

        WmsReminderPageRespVO respVO = new WmsReminderPageRespVO();
        respVO.setList(pageResult.getList().stream().map(this::buildReminderRespVO).toList());
        respVO.setUnfinishedCount(unfinishedCount);
        respVO.setCompletedCount(completedCount);
        respVO.setTotal(unfinishedCount + completedCount);
        return respVO;
    }

    @Override
    public WmsReminderDashboardRespVO getReminderDashboard() {
        cleanExpiredReminders();
        String creator = getLoginUserCreator();
        if (creator == null) {
            return emptyDashboardRespVO();
        }

        List<WmsReminderRespVO> activeReminderList = reminderMapper.selectUnfinishedList(getTodayStart(), creator).stream()
                .map(this::buildReminderRespVO)
                .filter(this::isRemindingToday)
                .limit(10)
                .toList();

        WmsReminderDashboardRespVO respVO = new WmsReminderDashboardRespVO();
        respVO.setRemindingCount((long) activeReminderList.size());
        respVO.setList(activeReminderList);
        return respVO;
    }

    /**
     * 校验提醒是否存在。
     *
     * @param id 提醒编号
     */
    private WmsReminderDO validateReminderExists(Long id) {
        String creator = getLoginUserCreator();
        if (creator == null) {
            throw exception(REMINDER_NOT_EXISTS);
        }
        WmsReminderDO reminder = reminderMapper.selectByIdAndCreator(id, creator);
        if (reminder == null) {
            throw exception(REMINDER_NOT_EXISTS);
        }
        return reminder;
    }

    /**
     * 校验提醒数据是否合法。
     *
     * @param deadlineTime 截止时间
     * @param advanceDays  提前提醒天数
     */
    private void validateReminderData(LocalDateTime deadlineTime, Integer advanceDays) {
        if (advanceDays == null || advanceDays < 0) {
            throw exception(REMINDER_ADVANCE_DAYS_INVALID);
        }
        LocalDate remindStartDate = deadlineTime.toLocalDate().minusDays(advanceDays);
        if (remindStartDate.isBefore(LocalDate.now())) {
            throw exception(REMINDER_REMIND_START_TIME_INVALID);
        }
    }

    /**
     * 逻辑删除已经超过截止日期的提醒。
     */
    private void cleanExpiredReminders() {
        String creator = getLoginUserCreator();
        if (creator == null) {
            return;
        }
        reminderMapper.markExpiredAsDeleted(creator, getTodayStart(), LocalDateTime.now());
    }

    /**
     * 获取已完成提醒数量。
     *
     * @return 已完成提醒数量
     */
    private long getCompletedCount(String creator) {
        if (creator == null) {
            return 0L;
        }
        Long count = reminderMapper.selectCompletedCount(creator, getTodayStart());
        return count == null ? 0L : count;
    }

    private String getLoginUserCreator() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return userId == null ? null : String.valueOf(userId);
    }

    private WmsReminderPageRespVO emptyPageRespVO() {
        WmsReminderPageRespVO respVO = new WmsReminderPageRespVO();
        respVO.setList(List.of());
        respVO.setUnfinishedCount(0L);
        respVO.setCompletedCount(0L);
        respVO.setTotal(0L);
        return respVO;
    }

    private WmsReminderDashboardRespVO emptyDashboardRespVO() {
        WmsReminderDashboardRespVO respVO = new WmsReminderDashboardRespVO();
        respVO.setRemindingCount(0L);
        respVO.setList(List.of());
        return respVO;
    }

    /**
     * 构建提醒响应数据。
     *
     * @param reminder 提醒 DO
     * @return 提醒响应 VO
     */
    private WmsReminderRespVO buildReminderRespVO(WmsReminderDO reminder) {
        WmsReminderRespVO respVO = BeanUtils.toBean(reminder, WmsReminderRespVO.class);
        respVO.setRemindStartTime(reminder.getDeadlineTime().toLocalDate()
                .minusDays(reminder.getAdvanceDays())
                .atStartOfDay());
        return respVO;
    }

    /**
     * 判断提醒是否处于今天正在提醒中。
     *
     * @param reminder 提醒响应
     * @return 是否正在提醒中
     */
    private boolean isRemindingToday(WmsReminderRespVO reminder) {
        LocalDate today = LocalDate.now();
        return !reminder.getRemindStartTime().toLocalDate().isAfter(today)
                && !reminder.getDeadlineTime().toLocalDate().isBefore(today);
    }

    private LocalDateTime getTodayStart() {
        return LocalDate.now().atStartOfDay();
    }
}
