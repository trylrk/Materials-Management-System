package cn.iocoder.yudao.module.wms.dal.mysql.tools;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.tools.ToolStockDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 工具库存 Mapper
 */
@Mapper
public interface ToolStockMapper extends BaseMapperX<ToolStockDO> {

    default ToolStockDO selectByToolId(Long toolId) {
        return selectOne(ToolStockDO::getToolId, toolId);
    }

    default List<ToolStockDO> selectListByToolIds(Collection<Long> toolIds) {
        return selectList(ToolStockDO::getToolId, toolIds);
    }

    default void deleteByToolId(Long toolId) {
        delete(new LambdaQueryWrapperX<ToolStockDO>().eq(ToolStockDO::getToolId, toolId));
    }

    @Delete("DELETE FROM zn_wms_tool_stock WHERE tool_id = #{toolId}")
    void physicalDeleteByToolId(Long toolId);
}
