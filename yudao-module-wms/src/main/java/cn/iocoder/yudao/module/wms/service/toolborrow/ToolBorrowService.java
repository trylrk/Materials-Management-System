package cn.iocoder.yudao.module.wms.service.toolborrow;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.wms.controller.admin.toolborrow.vo.*;
import cn.iocoder.yudao.module.wms.dal.dataobject.toolborrow.ToolBorrowDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 工具借出归还 Service 接口
 *
 * @author 李瑞康
 */
public interface ToolBorrowService {

    /**
     * 创建工具借出归还
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createToolBorrow(@Valid ToolBorrowSaveReqVO createReqVO);

    /**
     * 更新工具借出归还
     *
     * @param updateReqVO 更新信息
     */
    void updateToolBorrow(@Valid ToolBorrowSaveReqVO updateReqVO);

    /**
     * 删除工具借出归还
     *
     * @param id 编号
     */
    void deleteToolBorrow(Long id);

    /**
    * 批量删除工具借出归还
    *
    * @param ids 编号
    */
    void deleteToolBorrowListByIds(List<Long> ids);

    /**
     * 获得工具借出归还
     *
     * @param id 编号
     * @return 工具借出归还
     */
    ToolBorrowDO getToolBorrow(Long id);

    /**
     * 获得工具借出归还分页
     *
     * @param pageReqVO 分页查询
     * @return 工具借出归还分页
     */
    PageResult<ToolBorrowDO> getToolBorrowPage(ToolBorrowPageReqVO pageReqVO);

}