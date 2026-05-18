package cn.iocoder.yudao.module.wms.dal.mysql.product;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductStockDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

@Mapper
public interface WmsProductStockMapper extends BaseMapperX<WmsProductStockDO> {

    default WmsProductStockDO selectByProductIdAndProjectId(Long productId, Long projectId) {
        return selectOne(new LambdaQueryWrapperX<WmsProductStockDO>()
                .eq(WmsProductStockDO::getProductId, productId)
                .eq(WmsProductStockDO::getProjectId, projectId));
    }

    default List<WmsProductStockDO> selectListByProductId(Long productId) {
        return selectList(new LambdaQueryWrapperX<WmsProductStockDO>()
                .eq(WmsProductStockDO::getProductId, productId)
                .orderByAsc(WmsProductStockDO::getProjectId));
    }

    default List<WmsProductStockDO> selectListByProjectId(Long projectId) {
        return selectList(new LambdaQueryWrapperX<WmsProductStockDO>()
                .eq(WmsProductStockDO::getProjectId, projectId));
    }

    default Optional<WmsProductStockDO> selectUnallocatedStock(Long productId) {
        return Optional.ofNullable(selectOne(new LambdaQueryWrapperX<WmsProductStockDO>()
                .eq(WmsProductStockDO::getProductId, productId)
                .eq(WmsProductStockDO::getProjectId, 0L)));
    }

    default void deleteByProductId(Long productId) {
        delete(new LambdaQueryWrapperX<WmsProductStockDO>()
                .eq(WmsProductStockDO::getProductId, productId));
    }

}
