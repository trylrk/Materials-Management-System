package cn.iocoder.yudao.module.wms.dal.mysql.material;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.material.WmsMaterialStockDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * 材料库存 Mapper
 *
 * @author 华鼎物资管理
 */
@Mapper
public interface WmsMaterialStockMapper extends BaseMapperX<WmsMaterialStockDO> {

    default WmsMaterialStockDO selectByMaterialId(Long materialId) {
        return selectOne(WmsMaterialStockDO::getMaterialId, materialId);
    }

    default List<WmsMaterialStockDO> selectListByMaterialIds(Collection<Long> materialIds) {
        return selectList(WmsMaterialStockDO::getMaterialId, materialIds);
    }

    default void updateStock(Long materialId, BigDecimal stockQty) {
        update(WmsMaterialStockDO.builder().stockQty(stockQty).build(),
                new LambdaQueryWrapperX<WmsMaterialStockDO>()
                .eq(WmsMaterialStockDO::getMaterialId, materialId));
    }

    @Update("UPDATE zn_wms_material_stock SET stock_qty = IFNULL(stock_qty, 0) + #{increaseQty} WHERE id = #{id}")
    int increaseStockQty(Long id, BigDecimal increaseQty);

}

