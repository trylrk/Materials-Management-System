package cn.iocoder.yudao.module.wms.dal.mysql.material;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.material.vo.WmsMaterialPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.material.WmsMaterialDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 材料 Mapper
 *
 * @author 华鼎物资管理
 */
@Mapper
public interface WmsMaterialMapper extends BaseMapperX<WmsMaterialDO> {

    default PageResult<WmsMaterialDO> selectPage(WmsMaterialPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WmsMaterialDO>()
                .likeIfPresent(WmsMaterialDO::getName, reqVO.getName())
                .eqIfPresent(WmsMaterialDO::getMaterialType, reqVO.getMaterialType())
                .eqIfPresent(WmsMaterialDO::getUnitId, reqVO.getUnitId())
                .eqIfPresent(WmsMaterialDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(WmsMaterialDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WmsMaterialDO::getId));
    }

    default WmsMaterialDO selectByName(String name) {
        return selectOne(WmsMaterialDO::getName, name);
    }

    default List<WmsMaterialDO> selectListByName(String name) {
        return selectList(WmsMaterialDO::getName, name);
    }

    default List<WmsMaterialDO> selectListByUnitId(Long unitId) {
        return selectList(WmsMaterialDO::getUnitId, unitId);
    }

    default List<WmsMaterialDO> selectListByStatus(Integer status) {
        return selectList(WmsMaterialDO::getStatus, status);
    }

    default int updateStatusBatch(Collection<Long> ids, Integer status) {
        return update(new WmsMaterialDO().setStatus(status),
                new LambdaQueryWrapperX<WmsMaterialDO>().in(WmsMaterialDO::getId, ids));
    }

}
