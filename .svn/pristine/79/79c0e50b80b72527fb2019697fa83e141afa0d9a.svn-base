package cn.iocoder.yudao.module.wms.dal.mysql.tools;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsPageReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.tools.ToolsDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工具 Mapper
 */
@Mapper
public interface ToolsMapper extends BaseMapperX<ToolsDO> {

    default PageResult<ToolsDO> selectPage(ToolsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ToolsDO>()
                .likeIfPresent(ToolsDO::getToolName, reqVO.getToolName())
                .eqIfPresent(ToolsDO::getSpec1, reqVO.getSpec1())
                .eqIfPresent(ToolsDO::getSpec2, reqVO.getSpec2())
                .eqIfPresent(ToolsDO::getSpec3, reqVO.getSpec3())
                .eqIfPresent(ToolsDO::getUnitId, reqVO.getUnitId())
                .eqIfPresent(ToolsDO::getRemark, reqVO.getRemark())
                .eqIfPresent(ToolsDO::getStatus, reqVO.getStatus())
                .orderByDesc(ToolsDO::getId));
    }

    default Long selectCountByToolName(String toolName) {
        return selectCount(ToolsDO::getToolName, toolName);
    }

    default ToolsDO selectByToolName(String toolName) {
        return selectOne(ToolsDO::getToolName, toolName);
    }

    @Delete("DELETE FROM zn_wms_tool WHERE id = #{id}")
    void physicalDeleteById(Long id);
}
