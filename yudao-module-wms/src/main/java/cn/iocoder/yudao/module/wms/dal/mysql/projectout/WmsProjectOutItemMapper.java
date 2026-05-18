package cn.iocoder.yudao.module.wms.dal.mysql.projectout;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.projectout.WmsProjectOutItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WmsProjectOutItemMapper extends BaseMapperX<WmsProjectOutItemDO> {

    default List<WmsProjectOutItemDO> selectListByOutId(Long outId) {
        return selectList(new LambdaQueryWrapperX<WmsProjectOutItemDO>()
                .eq(WmsProjectOutItemDO::getOutId, outId)
                .orderByAsc(WmsProjectOutItemDO::getId));
    }

    default void deleteByOutId(Long outId) {
        delete(new LambdaQueryWrapperX<WmsProjectOutItemDO>().eq(WmsProjectOutItemDO::getOutId, outId));
    }

}
