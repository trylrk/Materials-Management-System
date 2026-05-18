package cn.iocoder.yudao.module.wms.service.productcheck;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.*;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemRespVO;
import cn.iocoder.yudao.module.wms.controller.admin.productcheck.vo.item.WmsProductCheckItemSaveReqVO;
import jakarta.validation.Valid;

import java.util.List;

public interface WmsProductCheckService {
    Long createProductCheck(@Valid WmsProductCheckSaveReqVO createReqVO);

    void updateProductCheck(@Valid WmsProductCheckSaveReqVO updateReqVO);

    void deleteProductCheck(Long id);

    WmsProductCheckRespVO getProductCheck(Long id);

    PageResult<WmsProductCheckRespVO> getProductCheckPage(WmsProductCheckPageReqVO pageReqVO);

    void confirmProductCheck(Long id);

    void cancelProductCheck(Long id, String cancelReason);

    List<WmsProductCheckItemRespVO> getProductCheckItemList(Long checkId);

    void saveProductCheckItem(@Valid WmsProductCheckItemSaveReqVO saveReqVO);
}
