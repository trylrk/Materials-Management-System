package cn.iocoder.yudao.module.wms.dal.mysql.toolborrow;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.toolborrow.vo.ToolBorrowPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow.ToolBorrowDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 工具借还主单 Mapper
 */
@Mapper
public interface ToolBorrowMapper extends BaseMapperX<ToolBorrowDO> {

    default List<ToolBorrowDO> selectListByReq(ToolBorrowPageReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<ToolBorrowDO>()
                .likeIfPresent(ToolBorrowDO::getLoanNo, reqVO.getLoanNo())
                .eqIfPresent(ToolBorrowDO::getProjectId, reqVO.getProjectId())
                .betweenIfPresent(ToolBorrowDO::getBorrowTime, reqVO.getBorrowTime())
                .betweenIfPresent(ToolBorrowDO::getReturnTime, reqVO.getReturnTime())
                .orderByDesc(ToolBorrowDO::getId));
    }

    default ToolBorrowDO selectByLoanNo(String loanNo) {
        return selectOne(new LambdaQueryWrapperX<ToolBorrowDO>().eq(ToolBorrowDO::getLoanNo, loanNo));
    }
}
