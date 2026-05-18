package cn.iocoder.yudao.module.wms.dal.mysql.reminder;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.reminder.vo.WmsReminderPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.reminder.WmsReminderDO;
import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 提醒 Mapper。
 */
@Mapper
public interface WmsReminderMapper extends BaseMapperX<WmsReminderDO> {

    /**
     * 分页查询提醒。
     *
     * @param reqVO 分页请求
     * @return 分页结果
     */
    default PageResult<WmsReminderDO> selectPage(WmsReminderPageReqVO reqVO, String creator) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsReminderDO>()
                .eq(WmsReminderDO::getCreator, creator)
                .likeIfPresent(WmsReminderDO::getContent, reqVO.getContent())
                .betweenIfPresent(WmsReminderDO::getDeadlineTime, reqVO.getDeadlineTime())
                .betweenIfPresent(WmsReminderDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(WmsReminderDO::getDeadlineTime)
                .orderByDesc(WmsReminderDO::getId));
    }

    default WmsReminderDO selectByIdAndCreator(Long id, String creator) {
        return selectOne(new LambdaQueryWrapperX<WmsReminderDO>()
                .eq(WmsReminderDO::getId, id)
                .eq(WmsReminderDO::getCreator, creator));
    }

    /**
     * 查询未完成提醒列表，用于首页轮换。
     *
     * @param todayStart 今日开始时间
     * @return 未完成提醒列表
     */
    default List<WmsReminderDO> selectUnfinishedList(LocalDateTime todayStart, String creator) {
        return selectList(new LambdaQueryWrapperX<WmsReminderDO>()
                .eq(WmsReminderDO::getCreator, creator)
                .ge(WmsReminderDO::getDeadlineTime, todayStart)
                .orderByAsc(WmsReminderDO::getDeadlineTime)
                .orderByDesc(WmsReminderDO::getId));
    }

    /**
     * 逻辑删除已经超过截止日期的提醒。
     *
     * @param tenantId   租户编号
     * @param todayStart 今日开始时间
     * @param now        当前时间
     * @return 更新数量
     */
    @InterceptorIgnore(tenantLine = "true")
    @Update("""
            UPDATE zn_wms_reminder
            SET deleted = 1, update_time = #{now}
            WHERE creator = #{creator}
              AND deleted = 0
              AND deadline_time < #{todayStart}
            """)
    int markExpiredAsDeleted(@Param("creator") String creator,
                             @Param("todayStart") LocalDateTime todayStart,
                             @Param("now") LocalDateTime now);

    /**
     * 统计已完成提醒数量。
     *
     * @param tenantId   租户编号
     * @param todayStart 今日开始时间
     * @return 已完成提醒数量
     */
    @InterceptorIgnore(tenantLine = "true")
    @Select("""
            SELECT COUNT(*)
            FROM zn_wms_reminder
            WHERE creator = #{creator}
              AND deleted = 1
              AND deadline_time < #{todayStart}
            """)
    Long selectCompletedCount(@Param("creator") String creator,
                              @Param("todayStart") LocalDateTime todayStart);
}
