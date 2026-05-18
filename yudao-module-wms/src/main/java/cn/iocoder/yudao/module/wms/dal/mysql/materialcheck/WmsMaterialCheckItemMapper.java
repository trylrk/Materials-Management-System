package cn.iocoder.yudao.module.wms.dal.mysql.materialcheck;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialcheck.WmsMaterialCheckItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 材料盘点单明细 Mapper
 *
 * @author Antigravity
 */
@Mapper
public interface WmsMaterialCheckItemMapper extends BaseMapperX<WmsMaterialCheckItemDO> {

    default List<WmsMaterialCheckItemDO> selectListByCheckId(Long checkId) {
        return selectList(new LambdaQueryWrapperX<WmsMaterialCheckItemDO>()
                .eq(WmsMaterialCheckItemDO::getCheckId, checkId));
    }

    default int deleteByCheckId(Long checkId) {
        return delete(new LambdaQueryWrapperX<WmsMaterialCheckItemDO>()
                .eq(WmsMaterialCheckItemDO::getCheckId, checkId));
    }
}
