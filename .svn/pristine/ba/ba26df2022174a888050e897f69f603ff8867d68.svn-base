package cn.iocoder.yudao.module.wms.service.product;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.wms.controller.admin.product.vo.*;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductDO;
import cn.iocoder.yudao.module.wms.dal.dataobject.product.WmsProductMaterialDO;

import java.math.BigDecimal;
import java.util.List;

public interface WmsProductService {

    Long createProduct(WmsProductSaveReqVO createReqVO);

    void updateProduct(WmsProductSaveReqVO updateReqVO);

    void deleteProduct(Long id);

    void batchDeleteProduct(List<Long> ids);

    WmsProductRespVO getProduct(Long id);

    PageResult<WmsProductRespVO> getProductPage(WmsProductPageReqVO pageReqVO);

    List<WmsProductSimpleRespVO> getProductSimpleList();

    void updateProductStatus(Long id, Integer status);

    void batchUpdateProductStatus(List<Long> ids, Integer status);

    void transferStock(WmsProductTransferReqVO transferReqVO);

    List<WmsProductBomRespVO> getProductBomList(Long productId);

    void saveProductBom(WmsProductBomSaveReqVO bomSaveReqVO);

    List<WmsProductStockRespVO> getProductStockList(Long productId);

    BigDecimal getProductUnallocatedStock(Long productId);

    Long saveProductStock(WmsProductStockSaveReqVO saveReqVO);

    void deleteProductStock(Long id);

    void saveProductStockList(Long productId, List<WmsProductStockSaveReqVO> stockList);

    PageResult<WmsProductRespVO> getProductPageByProject(WmsProductPageReqVO pageReqVO);

}
