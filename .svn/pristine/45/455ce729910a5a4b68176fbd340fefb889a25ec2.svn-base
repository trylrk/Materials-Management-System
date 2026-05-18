package cn.iocoder.yudao.module.wms.service.materialout;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.materialout.vo.MaterialOutPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.materialout.vo.MaterialOutSaveReqVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialout.WmsMaterialOutDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.materialout.WmsMaterialOutItemDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 材料出库 Service 接口
 *
 * @author Antigravity
 */
public interface WmsMaterialOutService {

    /**
     * 创建材料出库
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMaterialOut(@Valid MaterialOutSaveReqVO createReqVO);

    /**
     * 更新材料出库
     *
     * @param updateReqVO 更新信息
     */
    void updateMaterialOut(@Valid MaterialOutSaveReqVO updateReqVO);

    /**
     * 删除材料出库
     *
     * @param id 编号
     */
    void deleteMaterialOut(Long id);

    /**
     * 确认材料出库
     *
     * @param id 编号
     */
    void confirmMaterialOut(Long id);

    /**
     * 作废材料出库
     *
     * @param id 编号
     */
    void cancelMaterialOut(Long id);

    /**
     * 批量删除材料出库
     *
     * @param ids 编号列表
     */
    void batchDeleteMaterialOut(List<Long> ids);

    /**
     * 批量确认材料出库
     *
     * @param ids 编号列表
     */
    void batchConfirmMaterialOut(List<Long> ids);

    /**
     * 批量作废材料出库
     *
     * @param ids 编号列表
     */
    void batchCancelMaterialOut(List<Long> ids);

    /**
     * 获得材料出库
     *
     * @param id 编号
     * @return 材料出库
     */
    WmsMaterialOutDO getMaterialOut(Long id);

    /**
     * 获得材料出库明细列表
     *
     * @param outId 出库单ID
     * @return 材料出库明细列表
     */
    List<WmsMaterialOutItemDO> getMaterialOutItemList(Long outId);

    /**
     * 获得材料出库分页
     *
     * @param pageReqVO 分页查询
     * @return 材料出库分页
     */
    PageResult<WmsMaterialOutDO> getMaterialOutPage(MaterialOutPageReqVO pageReqVO);

}
