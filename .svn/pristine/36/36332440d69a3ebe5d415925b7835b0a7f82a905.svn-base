package cn.iocoder.yudao.module.wms.dal.mysql.materialcheck;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.materialcheck.vo.WmsMaterialCheckPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialcheck.WmsMaterialCheckDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

/**
 * 材料盘点单主表 Mapper
 *
 * @author Antigravity
 */
@Mapper
public interface WmsMaterialCheckMapper extends BaseMapperX<WmsMaterialCheckDO> {

    default PageResult<WmsMaterialCheckDO> selectPage(WmsMaterialCheckPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsMaterialCheckDO>()
                .inIfPresent(WmsMaterialCheckDO::getId, reqVO.getIds())
                .betweenIfPresent(WmsMaterialCheckDO::getCheckDate, reqVO.getCheckDate())
                .eqIfPresent(WmsMaterialCheckDO::getBizStatus, reqVO.getBizStatus())
                .betweenIfPresent(WmsMaterialCheckDO::getCreateTime, reqVO.getCreateTime())
                .and(StrUtil.isNotEmpty(reqVO.getCheckNo()), w -> w
                        .like(WmsMaterialCheckDO::getCheckNo, reqVO.getCheckNo())
                        .or()
                        .apply("EXISTS (SELECT 1 FROM zn_wms_material_check_item i " +
                                "JOIN zn_wms_material m ON i.material_id = m.id " +
                                "WHERE i.check_id = zn_wms_material_check.id AND m.name LIKE concat('%', {0}, '%') " +
                                "AND i.deleted = 0 AND m.deleted = 0)", reqVO.getCheckNo())
                )
                .orderByAsc(WmsMaterialCheckDO::getBizStatus)
                .orderByDesc(WmsMaterialCheckDO::getCheckDate)
                .orderByDesc(WmsMaterialCheckDO::getId));
    }

    default WmsMaterialCheckDO selectByCheckNo(String checkNo) {
        return selectOne(WmsMaterialCheckDO::getCheckNo, checkNo);
    }

    default int updateConfirmStatus(Long id, Integer bizStatus, LocalDateTime confirmTime) {
        return update(WmsMaterialCheckDO.builder().bizStatus(bizStatus).confirmTime(confirmTime).build(),
                new LambdaQueryWrapperX<WmsMaterialCheckDO>()
                        .eq(WmsMaterialCheckDO::getId, id));
    }
}
