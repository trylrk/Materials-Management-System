package cn.iocoder.yudao.module.wms.dal.mysql.productin;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.productin.WmsProductInItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WmsProductInItemMapper extends BaseMapperX<WmsProductInItemDO> {

    default List<WmsProductInItemDO> selectByInId(Long inId) {
        return selectList(WmsProductInItemDO::getInId, inId);
    }

    default void deleteByInId(Long inId) {
        delete(new LambdaQueryWrapperX<WmsProductInItemDO>()
                .eq(WmsProductInItemDO::getInId, inId));
    }

}
