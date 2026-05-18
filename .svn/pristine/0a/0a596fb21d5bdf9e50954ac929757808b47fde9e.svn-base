package cn.iocoder.yudao.module.wms.dal.mysql.materialout;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialout.WmsMaterialOutItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WmsMaterialOutItemMapper extends BaseMapperX<WmsMaterialOutItemDO> {

    default List<WmsMaterialOutItemDO> selectListByOutId(Long outId) {
        return selectList(new LambdaQueryWrapperX<WmsMaterialOutItemDO>()
                .eq(WmsMaterialOutItemDO::getOutId, outId)
                .orderByAsc(WmsMaterialOutItemDO::getId));
    }

    default void deleteByOutId(Long outId) {
        delete(new LambdaQueryWrapperX<WmsMaterialOutItemDO>().eq(WmsMaterialOutItemDO::getOutId, outId));
    }

}
