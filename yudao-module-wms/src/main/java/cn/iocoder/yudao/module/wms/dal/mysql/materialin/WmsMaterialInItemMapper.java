package cn.iocoder.yudao.module.wms.dal.mysql.materialin;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialin.WmsMaterialInItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 材料入库单明细 Mapper
 *
 * @author Antigravity
 */
@Mapper
public interface WmsMaterialInItemMapper extends BaseMapperX<WmsMaterialInItemDO> {

    default List<WmsMaterialInItemDO> selectListByInId(Long inId) {
        return selectList(WmsMaterialInItemDO::getInId, inId);
    }

    default void deleteByInId(Long inId) {
        delete(new LambdaQueryWrapperX<WmsMaterialInItemDO>()
                .eq(WmsMaterialInItemDO::getInId, inId));
    }
    
    default Long selectCountByMaterialId(Long materialId) {
        return selectCount(WmsMaterialInItemDO::getMaterialId, materialId);
    }
}
