package cn.iocoder.yudao.module.wms.dal.mysql.productcheck;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.productcheck.WmsProductCheckItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WmsProductCheckItemMapper extends BaseMapperX<WmsProductCheckItemDO> {

    default List<WmsProductCheckItemDO> selectByCheckId(Long checkId) {
        return selectList(WmsProductCheckItemDO::getCheckId, checkId);
    }

    default void deleteByCheckId(Long checkId) {
        delete(new LambdaQueryWrapperX<WmsProductCheckItemDO>()
                .eq(WmsProductCheckItemDO::getCheckId, checkId));
    }

}
