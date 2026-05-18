package cn.iocoder.yudao.module.wms.dal.mysql.materialin;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.materialin.vo.MaterialInPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialin.WmsMaterialInDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

/**
 * 材料入库单主表 Mapper
 *
 * @author Antigravity
 */
@Mapper
public interface WmsMaterialInMapper extends BaseMapperX<WmsMaterialInDO> {

    default PageResult<WmsMaterialInDO> selectPage(MaterialInPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsMaterialInDO>()
                .inIfPresent(WmsMaterialInDO::getId, reqVO.getIds())
                .betweenIfPresent(WmsMaterialInDO::getInDate, reqVO.getInDate())
                .eqIfPresent(WmsMaterialInDO::getStatus, reqVO.getStatus())
                .eqIfPresent(WmsMaterialInDO::getBizStatus, reqVO.getBizStatus())
                .betweenIfPresent(WmsMaterialInDO::getCreateTime, reqVO.getCreateTime())
                .and(StrUtil.isNotEmpty(reqVO.getInNo()), w -> w
                        .like(WmsMaterialInDO::getInNo, reqVO.getInNo())
                        .or()
                        .apply("EXISTS (SELECT 1 FROM zn_wms_material_in_item i " +
                                "JOIN zn_wms_material m ON i.material_id = m.id " +
                                "WHERE i.in_id = zn_wms_material_in.id AND m.name LIKE concat('%', {0}, '%') " +
                                "AND i.deleted = 0 AND m.deleted = 0)", reqVO.getInNo())
                )
                .orderByDesc(WmsMaterialInDO::getId));
    }

    default WmsMaterialInDO selectByInNo(String inNo) {
        return selectOne(WmsMaterialInDO::getInNo, inNo);
    }

    default int updateConfirmStatus(Long id, Integer bizStatus, LocalDateTime confirmTime) {
        return update(WmsMaterialInDO.builder().bizStatus(bizStatus).confirmTime(confirmTime).build(),
                new LambdaQueryWrapperX<WmsMaterialInDO>()
                        .eq(WmsMaterialInDO::getId, id));
    }
}
