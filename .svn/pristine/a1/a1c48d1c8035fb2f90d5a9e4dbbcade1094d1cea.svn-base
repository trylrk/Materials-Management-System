package cn.iocoder.yudao.module.wms.service.tools;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsImportRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsImportVO;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.tools.vo.ToolsSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.tools.ToolsDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 工具 Service 接口
 *
 * @author 李瑞康
 */
public interface ToolsService {

    /**
     * 创建工具
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTools(@Valid ToolsSaveReqVO createReqVO);

    /**
     * 更新工具
     *
     * @param updateReqVO 更新信息
     */
    void updateTools(@Valid ToolsSaveReqVO updateReqVO);

    /**
     * 删除工具
     *
     * @param id 编号
     */
    void deleteTools(Long id);

    /**
     * 批量删除工具
     *
     * @param ids 编号
     */
    void deleteToolsListByIds(List<Long> ids);

    /**
     * 获得工具
     *
     * @param id 编号
     * @return 工具
     */
    ToolsDO getTools(Long id);

    /**
     * 获得工具分页
     *
     * @param pageReqVO 分页查询
     * @return 工具分页
     */
    PageResult<ToolsDO> getToolsPage(ToolsPageReqVO pageReqVO);

    /**
     * 获得工具精简列表
     */
    List<ToolsDO> getToolsSimpleList();

    /**
     * 导入工具
     *
     * @param list 工具列表
     * @param updateSupport 是否更新
     * @return 导入结果
     */
    ToolsImportRespVO importTools(List<ToolsImportVO> list, Boolean updateSupport);

}