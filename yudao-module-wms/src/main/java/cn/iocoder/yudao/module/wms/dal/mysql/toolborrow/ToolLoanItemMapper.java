package cn.iocoder.yudao.module.wms.dal.mysql.toolborrow;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow.ToolLoanItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 工具借还明细 Mapper
 */
@Mapper
public interface ToolLoanItemMapper extends BaseMapperX<ToolLoanItemDO> {

    default List<ToolLoanItemDO> selectListByLoanIds(Collection<Long> loanIds) {
        return selectList(ToolLoanItemDO::getLoanId, loanIds);
    }

    default List<ToolLoanItemDO> selectListByToolIds(Collection<Long> toolIds) {
        return selectList(ToolLoanItemDO::getToolId, toolIds);
    }

    default List<ToolLoanItemDO> selectListByLoanId(Long loanId) {
        return selectList(ToolLoanItemDO::getLoanId, loanId);
    }

    default void deleteByLoanId(Long loanId) {
        delete(new LambdaQueryWrapperX<ToolLoanItemDO>().eq(ToolLoanItemDO::getLoanId, loanId));
    }
}
