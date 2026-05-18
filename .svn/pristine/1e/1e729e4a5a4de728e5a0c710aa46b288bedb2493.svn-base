package cn.iocoder.yudao.module.wms.service.productin;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.WmsProductInPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.WmsProductInRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.productin.vo.WmsProductInSaveReqVO;

import java.util.List;

public interface WmsProductInService {

    Long createProductIn(WmsProductInSaveReqVO createReqVO);

    void updateProductIn(WmsProductInSaveReqVO updateReqVO);

    void deleteProductIn(Long id);

    WmsProductInRespVO getProductIn(Long id);

    PageResult<WmsProductInRespVO> getProductInPage(WmsProductInPageReqVO pageReqVO);

    List<WmsProductInRespVO> getProductInListByProjectId(Long projectId);

    void confirmProductIn(Long id, String confirmRemark);

    void cancelProductIn(Long id);

    void batchConfirmProductIn(List<Long> ids);

    void batchCancelProductIn(List<Long> ids);

}
