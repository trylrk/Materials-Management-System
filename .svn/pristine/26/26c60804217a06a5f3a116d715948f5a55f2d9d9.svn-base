package cn.iocoder.yudao.module.wms.dal.mysql.product;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductMaterialDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WmsProductMaterialMapper extends BaseMapperX<WmsProductMaterialDO> {

    default List<WmsProductMaterialDO> selectListByProductId(Long productId) {
        return selectList(new LambdaQueryWrapperX<WmsProductMaterialDO>()
                .eq(WmsProductMaterialDO::getProductId, productId)
                .orderByDesc(WmsProductMaterialDO::getId));
    }

    default WmsProductMaterialDO selectByProductIdAndMaterialId(Long productId, Long materialId) {
        return selectOne(new LambdaQueryWrapperX<WmsProductMaterialDO>()
                .eq(WmsProductMaterialDO::getProductId, productId)
                .eq(WmsProductMaterialDO::getMaterialId, materialId));
    }

    default void deleteByProductId(Long productId) {
        delete(new LambdaQueryWrapperX<WmsProductMaterialDO>()
                .eq(WmsProductMaterialDO::getProductId, productId));
    }

}
