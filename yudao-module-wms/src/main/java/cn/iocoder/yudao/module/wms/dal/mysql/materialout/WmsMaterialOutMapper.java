package cn.iocoder.yudao.module.wms.dal.mysql.materialout;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.materialout.vo.MaterialOutPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialout.WmsMaterialOutDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

@Mapper
public interface WmsMaterialOutMapper extends BaseMapperX<WmsMaterialOutDO> {

    default PageResult<WmsMaterialOutDO> selectPage(MaterialOutPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsMaterialOutDO>()
                .inIfPresent(WmsMaterialOutDO::getId, reqVO.getIds())
                .eqIfPresent(WmsMaterialOutDO::getOutMode, reqVO.getOutMode())
                .eqIfPresent(WmsMaterialOutDO::getProjectId, reqVO.getProjectId())
                .eqIfPresent(WmsMaterialOutDO::getBizStatus, reqVO.getBizStatus())
                .eqIfPresent(WmsMaterialOutDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(WmsMaterialOutDO::getOutDate, reqVO.getOutDate())
                .betweenIfPresent(WmsMaterialOutDO::getCreateTime, reqVO.getCreateTime())
                .and(StrUtil.isNotEmpty(reqVO.getOutNo()), w -> w
                        .like(WmsMaterialOutDO::getOutNo, reqVO.getOutNo())
                        .or()
                        .apply("EXISTS (SELECT 1 FROM zn_wms_material_out_item i " +
                                "JOIN zn_wms_material m ON i.material_id = m.id " +
                                "WHERE i.out_id = zn_wms_material_out.id AND m.name LIKE concat('%', {0}, '%') " +
                                "AND i.deleted = 0 AND m.deleted = 0)", reqVO.getOutNo())
                )
                .orderByDesc(WmsMaterialOutDO::getId));
    }

    default WmsMaterialOutDO selectByOutNo(String outNo) {
        return selectOne(WmsMaterialOutDO::getOutNo, outNo);
    }

    default void updateConfirmStatus(Long id, Integer bizStatus, LocalDateTime confirmTime) {
        update(new WmsMaterialOutDO().setBizStatus(bizStatus).setConfirmTime(confirmTime),
                new LambdaQueryWrapperX<WmsMaterialOutDO>().eq(WmsMaterialOutDO::getId, id));
    }

}
