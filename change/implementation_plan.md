# 优化盘点物资选择逻辑

在小程序端“产品盘点”功能中，添加产品时应从 `zn_wms_product_stock` 表（按项目维度）获取属于该项目的盘点产品列表及库存数量，并将库存数量作为“账面数量（应有数量）”。

## 用户复查

> [!IMPORTANT]
> 接口 `/wms/product/stock/list-by-project` 当前在后端缺失，需要新增。
> 同时需要调整 `WmsProductStockRespVO` 以包含产品名称、规格和单位等信息，供小程序展示。

## 提议的变更

### 后端 (yudao-module-wms)

#### [MODIFY] [WmsProductStockRespVO.java](file:///d:/svn/codes/yudao-module-wms/src/main/java/cn/iocoder/yudao/module/wms/controller/admin/product/vo/WmsProductStockRespVO.java)
- 增加字段：`productName` (String), `spec1` (String), `spec2` (String), `spec3` (String), `unitName` (String)。

#### [MODIFY] [WmsProductService.java](file:///d:/svn/codes/yudao-module-wms/src/main/java/cn/iocoder/yudao/module/wms/service/product/WmsProductService.java)
- 定义方法 `List<WmsProductStockRespVO> getProductStockListByProject(Long projectId)`。

#### [MODIFY] [WmsProductServiceImpl.java](file:///d:/svn/codes/yudao-module-wms/src/main/java/cn/iocoder/yudao/module/wms/service/product/WmsProductServiceImpl.java)
- 实现上述方法：通过 `productStockMapper` 查询指定项目的库存明细，并补全产品基础信息。

#### [MODIFY] [WmsProductController.java](file:///d:/svn/codes/yudao-module-wms/src/main/java/cn/iocoder/yudao/module/wms/controller/admin/product/WmsProductController.java)
- 暴露接口 `@GetMapping("/stock/list-by-project")`。

### 前端 (小程序)

#### [MODIFY] [form.vue](file:///d:/svn/codes/yudao-ui/yudao-ui-admin-uniapp/pages/productCheck/form.vue)
- 检查 `selectProduct` 方法，确保 `bookQty`（应有数量）和 `actualQty`（完成盘点默认值）正确使用接口返回的 `stockQty`。

## 验证计划

### 自动化测试
- 使用 POSTMAN 或类似工具测试接口 `/admin-api/wms/product/stock/list-by-project?projectId=xxx`，确保返回包含产品详情和库存数量的数据。

### 手动验证
- 在小程序端：
  1. 进入“产品盘点”，选择一个有库存的项目。
  2. 点击“添加盘点产品”，验证弹出的列表中仅显示该项目下的产品。
  3. 选择产品后，验证“应有数量”显示为正确的库存数量。
