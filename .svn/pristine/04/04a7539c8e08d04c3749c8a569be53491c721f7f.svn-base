package cn.iocoder.yudao.module.wms.dal.mysql.projectout;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.projectout.vo.WmsProjectOutPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.projectout.WmsProjectOutDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WmsProjectOutMapper extends BaseMapperX<WmsProjectOutDO> {

    default PageResult<WmsProjectOutDO> selectPage(WmsProjectOutPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsProjectOutDO>()
                .eqIfPresent(WmsProjectOutDO::getProjectId, reqVO.getProjectId())
                .eqIfPresent(WmsProjectOutDO::getBizStatus, reqVO.getBizStatus())
                .eqIfPresent(WmsProjectOutDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(WmsProjectOutDO::getOutDate, reqVO.getOutDate())
                .betweenIfPresent(WmsProjectOutDO::getCreateTime, reqVO.getCreateTime())
                .likeIfPresent(WmsProjectOutDO::getOutNo, reqVO.getOutNo())
                .and(StrUtil.isNotBlank(reqVO.getProjectName()), wrapper -> wrapper
                        .apply("EXISTS (SELECT 1 FROM zn_wms_project p WHERE p.id = zn_wms_project_out.project_id " +
                                "AND p.deleted = 0 AND p.name LIKE concat('%', {0}, '%'))", reqVO.getProjectName()))
                .and(StrUtil.isNotBlank(reqVO.getProjectCode()), wrapper -> wrapper
                        .apply("EXISTS (SELECT 1 FROM zn_wms_project p WHERE p.id = zn_wms_project_out.project_id " +
                                "AND p.deleted = 0 AND p.code LIKE concat('%', {0}, '%'))", reqVO.getProjectCode()))
                .orderByDesc(WmsProjectOutDO::getId));
    }

    default PageResult<WmsProjectOutDO> selectReviewPage(WmsProjectOutPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsProjectOutDO>()
                .eqIfPresent(WmsProjectOutDO::getProjectId, reqVO.getProjectId())
                .eqIfPresent(WmsProjectOutDO::getBizStatus, reqVO.getBizStatus())
                .eqIfPresent(WmsProjectOutDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(WmsProjectOutDO::getOutDate, reqVO.getOutDate())
                .betweenIfPresent(WmsProjectOutDO::getCreateTime, reqVO.getCreateTime())
                .likeIfPresent(WmsProjectOutDO::getOutNo, reqVO.getOutNo())
                .and(StrUtil.isNotBlank(reqVO.getProjectName()), wrapper -> wrapper
                        .apply("EXISTS (SELECT 1 FROM zn_wms_project p WHERE p.id = zn_wms_project_out.project_id " +
                                "AND p.deleted = 0 AND p.name LIKE concat('%', {0}, '%'))", reqVO.getProjectName()))
                .and(StrUtil.isNotBlank(reqVO.getProjectCode()), wrapper -> wrapper
                        .apply("EXISTS (SELECT 1 FROM zn_wms_project p WHERE p.id = zn_wms_project_out.project_id " +
                                "AND p.deleted = 0 AND p.code LIKE concat('%', {0}, '%'))", reqVO.getProjectCode()))
                .last("ORDER BY CASE biz_status " +
                        "WHEN 1 THEN 0 " +
                        "WHEN 0 THEN 1 " +
                        "WHEN 2 THEN 2 " +
                        "WHEN 3 THEN 3 " +
                        "ELSE 99 END ASC, create_time DESC, id DESC"));
    }

    default PageResult<WmsProjectOutDO> selectMyProjectOutPage(WmsProjectOutPageReqVO reqVO, Long managerId) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsProjectOutDO>()
                .eqIfPresent(WmsProjectOutDO::getProjectId, reqVO.getProjectId())
                .eqIfPresent(WmsProjectOutDO::getBizStatus, reqVO.getBizStatus())
                .eqIfPresent(WmsProjectOutDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(WmsProjectOutDO::getOutDate, reqVO.getOutDate())
                .betweenIfPresent(WmsProjectOutDO::getCreateTime, reqVO.getCreateTime())
                .likeIfPresent(WmsProjectOutDO::getOutNo, reqVO.getOutNo())
                .and(wrapper -> wrapper
                        .apply("EXISTS (SELECT 1 FROM zn_wms_project p WHERE p.id = zn_wms_project_out.project_id " +
                                "AND p.deleted = 0 AND p.manager_id = {0})", managerId))
                .and(StrUtil.isNotBlank(reqVO.getProjectName()), wrapper -> wrapper
                        .apply("EXISTS (SELECT 1 FROM zn_wms_project p WHERE p.id = zn_wms_project_out.project_id " +
                                "AND p.deleted = 0 AND p.manager_id = {0} AND p.name LIKE concat('%', {1}, '%'))",
                                managerId, reqVO.getProjectName()))
                .and(StrUtil.isNotBlank(reqVO.getProjectCode()), wrapper -> wrapper
                        .apply("EXISTS (SELECT 1 FROM zn_wms_project p WHERE p.id = zn_wms_project_out.project_id " +
                                "AND p.deleted = 0 AND p.manager_id = {0} AND p.code LIKE concat('%', {1}, '%'))",
                                managerId, reqVO.getProjectCode()))
                .orderByDesc(WmsProjectOutDO::getId));
    }

    default PageResult<WmsProjectOutDO> selectMyProjectOutDetailPage(WmsProjectOutPageReqVO reqVO, Long managerId) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsProjectOutDO>()
                .eqIfPresent(WmsProjectOutDO::getProjectId, reqVO.getProjectId())
                .eqIfPresent(WmsProjectOutDO::getBizStatus, reqVO.getBizStatus())
                .eqIfPresent(WmsProjectOutDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(WmsProjectOutDO::getOutDate, reqVO.getOutDate())
                .betweenIfPresent(WmsProjectOutDO::getCreateTime, reqVO.getCreateTime())
                .likeIfPresent(WmsProjectOutDO::getOutNo, reqVO.getOutNo())
                .and(wrapper -> wrapper
                        .apply("EXISTS (SELECT 1 FROM zn_wms_project p WHERE p.id = zn_wms_project_out.project_id " +
                                "AND p.deleted = 0 AND p.manager_id = {0})", managerId))
                .and(StrUtil.isNotBlank(reqVO.getProjectName()), wrapper -> wrapper
                        .apply("EXISTS (SELECT 1 FROM zn_wms_project p WHERE p.id = zn_wms_project_out.project_id " +
                                        "AND p.deleted = 0 AND p.manager_id = {0} AND p.name LIKE concat('%', {1}, '%'))",
                                managerId, reqVO.getProjectName()))
                .and(StrUtil.isNotBlank(reqVO.getProjectCode()), wrapper -> wrapper
                        .apply("EXISTS (SELECT 1 FROM zn_wms_project p WHERE p.id = zn_wms_project_out.project_id " +
                                        "AND p.deleted = 0 AND p.manager_id = {0} AND p.code LIKE concat('%', {1}, '%'))",
                                managerId, reqVO.getProjectCode()))
                .last("ORDER BY CASE biz_status " +
                        "WHEN 1 THEN 0 " +
                        "WHEN 2 THEN 1 " +
                        "WHEN 3 THEN 2 " +
                        "ELSE 99 END ASC, out_date DESC, id DESC"));
    }

    default WmsProjectOutDO selectByOutNo(String outNo) {
        return selectOne(WmsProjectOutDO::getOutNo, outNo);
    }

    default List<WmsProjectOutDO> selectListByProjectId(Long projectId) {
        return selectList(new LambdaQueryWrapperX<WmsProjectOutDO>()
                .eqIfPresent(WmsProjectOutDO::getProjectId, projectId)
                .orderByDesc(WmsProjectOutDO::getId));
    }

}
