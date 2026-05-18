# ERP 数据文档（MySQL）

来源 SQL：`d:\projects\2026\yudao-all\ruoyi-vue-pro-boot\trunk\sql\mysql\erp-2024-05-03.sql`
生成时间：2026-03-20 11:42:41

共包含 33 张表。

## 表清单

* `erp_account`：ERP 结算账户
* `erp_customer`：ERP 客户表
* `erp_finance_payment`：ERP 付款单表
* `erp_finance_payment_item`：ERP 付款项表
* `erp_finance_receipt`：ERP 收款单表
* `erp_finance_receipt_item`：ERP 收款项表
* `erp_product`：ERP 产品表
* `erp_product_category`：ERP 产品分类
* `erp_product_unit`：ERP 产品单位表
* `erp_purchase_in`：ERP 采购入库表
* `erp_purchase_in_items`：ERP 销售入库项表
* `erp_purchase_order`：ERP 采购订单表
* `erp_purchase_order_items`：ERP 采购订单项表
* `erp_purchase_return`：ERP 采购退货表
* `erp_purchase_return_items`：ERP 采购退货项表
* `erp_sale_order`：ERP 销售订单表
* `erp_sale_order_items`：ERP 销售订单项表
* `erp_sale_out`：ERP 销售出库表
* `erp_sale_out_items`：ERP 销售出库项表
* `erp_sale_return`：ERP 销售退货表
* `erp_sale_return_items`：ERP 销售退货项表
* `erp_stock`：ERP 产品库存表
* `erp_stock_check`：ERP 库存盘点单表
* `erp_stock_check_item`：ERP 库存盘点项表
* `erp_stock_in`：ERP 其它入库单表
* `erp_stock_in_item`：ERP 其它入库单项表
* `erp_stock_move`：ERP 库存调拨单表
* `erp_stock_move_item`：ERP 库存调拨项表
* `erp_stock_out`：ERP 其它入库单表
* `erp_stock_out_item`：ERP 其它出库单项表
* `erp_stock_record`：ERP 产品库存明细表
* `erp_supplier`：ERP 供应商表
* `erp_warehouse`：ERP 仓库表

---

## 表结构详情

### 表名：erp_account

**表描述**：ERP 结算账户

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 结算账户编号 | 是 |
| name | varchar(255) | 账户名称 | 否 |
| no | varchar(50) | 账户编码 | 否 |
| remark | varchar(255) | 备注 | 否 |
| status | tinyint | 开启状态 | 否 |
| sort | int | 排序 | 否 |
| default_status | bit(1) | 是否默认 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_customer

**表描述**：ERP 客户表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 客户编号 | 是 |
| name | varchar(255) | 客户名称 | 否 |
| contact | varchar(100) | 联系人 | 否 |
| mobile | varchar(30) | 手机号码 | 否 |
| telephone | varchar(30) | 联系电话 | 否 |
| email | varchar(50) | 电子邮箱 | 否 |
| fax | varchar(30) | 传真 | 否 |
| remark | varchar(255) | 备注 | 否 |
| status | tinyint | 开启状态 | 否 |
| sort | int | 排序 | 否 |
| tax_no | varchar(50) | 纳税人识别号 | 否 |
| tax_percent | decimal(24, 6) | 税率 | 否 |
| bank_name | varchar(50) | 开户行 | 否 |
| bank_account | varchar(50) | 开户账号 | 否 |
| bank_address | varchar(50) | 开户地址 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_finance_payment

**表描述**：ERP 付款单表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| no | varchar(255) | 付款单号 | 否 |
| status | tinyint | 状态 | 否 |
| payment_time | datetime | 付款时间 | 否 |
| finance_user_id | bigint | 财务人员编号 | 否 |
| supplier_id | bigint | 供应商编号 | 否 |
| account_id | bigint | 付款账户编号 | 否 |
| total_price | decimal(24, 6) | 合计价格，单位：元 | 否 |
| discount_price | decimal(24, 6) | 优惠金额，单位：元 | 否 |
| payment_price | decimal(24, 6) | 实付金额，单位：分 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_finance_payment_item

**表描述**：ERP 付款项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| payment_id | bigint | 付款单编号 | 否 |
| biz_type | tinyint | 业务类型 | 否 |
| biz_id | bigint | 业务编号 | 否 |
| biz_no | varchar(255) | 业务单号 | 否 |
| total_price | decimal(24, 6) | 应付欠款，单位：分 | 否 |
| paid_price | decimal(24, 6) | 已付欠款，单位：分 | 否 |
| payment_price | decimal(24, 6) | 本次付款，单位：分 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_finance_receipt

**表描述**：ERP 收款单表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| no | varchar(255) | 收款单号 | 否 |
| status | tinyint | 状态 | 否 |
| receipt_time | datetime | 收款时间 | 否 |
| finance_user_id | bigint | 财务人员编号 | 否 |
| customer_id | bigint | 客户编号 | 否 |
| account_id | bigint | 收款账户编号 | 否 |
| total_price | decimal(24, 6) | 合计价格，单位：元 | 否 |
| discount_price | decimal(24, 6) | 优惠金额，单位：元 | 否 |
| receipt_price | decimal(24, 6) | 实收金额，单位：分 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_finance_receipt_item

**表描述**：ERP 收款项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| receipt_id | bigint | 收款单编号 | 否 |
| biz_type | tinyint | 业务类型 | 否 |
| biz_id | bigint | 业务编号 | 否 |
| biz_no | varchar(255) | 业务单号 | 否 |
| total_price | decimal(24, 6) | 应收金额，单位：分 | 否 |
| receipted_price | decimal(24, 6) | 已收金额，单位：分 | 否 |
| receipt_price | decimal(24, 6) | 本次收款，单位：分 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_product

**表描述**：ERP 产品表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 产品编号 | 是 |
| name | varchar(100) | 产品名称 | 否 |
| bar_code | varchar(50) | 产品条码 | 否 |
| category_id | bigint | 产品分类编号 | 否 |
| unit_id | int | 单位编号 | 否 |
| status | tinyint | 产品状态 | 否 |
| standard | varchar(100) | 产品规格 | 否 |
| remark | varchar(500) | 产品备注 | 否 |
| expiry_day | int | 保质期天数 | 否 |
| weight | decimal(24, 6) | 基础重量（kg） | 否 |
| purchase_price | decimal(24, 6) | 采购价格，单位：元 | 否 |
| sale_price | decimal(24, 6) | 销售价格，单位：元 | 否 |
| min_price | decimal(24, 6) | 最低价格，单位：元 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_product_category

**表描述**：ERP 产品分类

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 分类编号 | 是 |
| parent_id | bigint | 父分类编号 | 否 |
| name | varchar(255) | 分类名称 | 否 |
| code | varchar(100) | 分类编码 | 否 |
| sort | int | 分类排序 | 否 |
| status | tinyint | 开启状态 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_product_unit

**表描述**：ERP 产品单位表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 单位编号 | 是 |
| name | varchar(50) | 单位名字 | 否 |
| status | tinyint | 单位状态 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_purchase_in

**表描述**：ERP 采购入库表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| no | varchar(255) | 采购入库编号 | 否 |
| status | tinyint | 采购状态 | 否 |
| supplier_id | bigint | 供应商编号 | 否 |
| account_id | bigint | 结算账户编号 | 否 |
| in_time | datetime | 入库时间 | 否 |
| order_id | bigint | 采购订单编号 | 否 |
| order_no | varchar(255) | 采购订单号 | 否 |
| total_count | decimal(24, 6) | 合计数量 | 否 |
| total_price | decimal(24, 6) | 合计价格，单位：元 | 否 |
| payment_price | decimal(24, 6) | 已付款金额，单位：元 | 否 |
| total_product_price | decimal(24, 6) | 合计产品价格，单位：元 | 否 |
| total_tax_price | decimal(24, 6) | 合计税额，单位：元 | 否 |
| discount_percent | decimal(24, 6) | 优惠率，百分比 | 否 |
| discount_price | decimal(24, 6) | 优惠金额，单位：元 | 否 |
| other_price | decimal(24, 6) | 其它金额，单位：元 | 否 |
| file_url | varchar(512) | 附件地址 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

1. UNIQUE：`no`（no）

### 表名：erp_purchase_in_items

**表描述**：ERP 销售入库项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| in_id | bigint | 采购入库编号 | 否 |
| order_item_id | bigint | 采购订单项编号 | 否 |
| warehouse_id | bigint | 仓库编号 | 否 |
| product_id | bigint | 产品编号 | 否 |
| product_unit_id | bigint | 产品单位单位 | 否 |
| product_price | decimal(24, 6) | 产品单价 | 否 |
| count | decimal(24, 6) | 数量 | 否 |
| total_price | decimal(24, 6) | 总价 | 否 |
| tax_percent | decimal(24, 6) | 税率，百分比 | 否 |
| tax_price | decimal(24, 6) | 税额，单位：元 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_purchase_order

**表描述**：ERP 采购订单表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| no | varchar(255) | 采购单编号 | 否 |
| status | tinyint | 采购状态 | 否 |
| supplier_id | bigint | 供应商编号 | 否 |
| account_id | bigint | 结算账户编号 | 否 |
| order_time | datetime | 采购时间 | 否 |
| total_count | decimal(24, 6) | 合计数量 | 否 |
| total_price | decimal(24, 6) | 合计价格，单位：元 | 否 |
| total_product_price | decimal(24, 6) | 合计产品价格，单位：元 | 否 |
| total_tax_price | decimal(24, 6) | 合计税额，单位：元 | 否 |
| discount_percent | decimal(24, 6) | 优惠率，百分比 | 否 |
| discount_price | decimal(24, 6) | 优惠金额，单位：元 | 否 |
| deposit_price | decimal(24, 6) | 定金金额，单位：元 | 否 |
| file_url | varchar(512) | 附件地址 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| in_count | decimal(24, 6) | 采购入库数量 | 否 |
| return_count | decimal(24, 6) | 采购退货数量 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

1. UNIQUE：`no`（no）

### 表名：erp_purchase_order_items

**表描述**：ERP 采购订单项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| order_id | bigint | 采购订单编号 | 否 |
| product_id | bigint | 产品编号 | 否 |
| product_unit_id | bigint | 产品单位单位 | 否 |
| product_price | decimal(24, 6) | 产品单价 | 否 |
| count | decimal(24, 6) | 数量 | 否 |
| total_price | decimal(24, 6) | 总价 | 否 |
| tax_percent | decimal(24, 6) | 税率，百分比 | 否 |
| tax_price | decimal(24, 6) | 税额，单位：元 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| in_count | decimal(24, 6) | 采购入库数量 | 否 |
| return_count | decimal(24, 6) | 采购退货数量 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_purchase_return

**表描述**：ERP 采购退货表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| no | varchar(255) | 采购退货编号 | 否 |
| status | tinyint | 退货状态 | 否 |
| supplier_id | bigint | 供应商编号 | 否 |
| account_id | bigint | 结算账户编号 | 否 |
| return_time | datetime | 退货时间 | 否 |
| order_id | bigint | 采购订单编号 | 否 |
| order_no | varchar(255) | 采购订单号 | 否 |
| total_count | decimal(24, 6) | 合计数量 | 否 |
| total_price | decimal(24, 6) | 合计价格，单位：元 | 否 |
| refund_price | decimal(24, 6) | 已退款金额，单位：元 | 否 |
| total_product_price | decimal(24, 6) | 合计产品价格，单位：元 | 否 |
| total_tax_price | decimal(24, 6) | 合计税额，单位：元 | 否 |
| discount_percent | decimal(24, 6) | 优惠率，百分比 | 否 |
| discount_price | decimal(24, 6) | 优惠金额，单位：元 | 否 |
| other_price | decimal(24, 6) | 其它金额，单位：元 | 否 |
| file_url | varchar(512) | 附件地址 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

1. UNIQUE：`no`（no）

### 表名：erp_purchase_return_items

**表描述**：ERP 采购退货项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| return_id | bigint | 采购退货编号 | 否 |
| order_item_id | bigint | 采购订单项编号 | 否 |
| warehouse_id | bigint | 仓库编号 | 否 |
| product_id | bigint | 产品编号 | 否 |
| product_unit_id | bigint | 产品单位单位 | 否 |
| product_price | decimal(24, 6) | 产品单价 | 否 |
| count | decimal(24, 6) | 数量 | 否 |
| total_price | decimal(24, 6) | 总价 | 否 |
| tax_percent | decimal(24, 6) | 税率，百分比 | 否 |
| tax_price | decimal(24, 6) | 税额，单位：元 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_sale_order

**表描述**：ERP 销售订单表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| no | varchar(255) | 销售单编号 | 否 |
| status | tinyint | 销售状态 | 否 |
| customer_id | bigint | 客户编号 | 否 |
| account_id | bigint | 结算账户编号 | 否 |
| sale_user_id | bigint | 销售用户编号 | 否 |
| order_time | datetime | 下单时间 | 否 |
| total_count | decimal(24, 6) | 合计数量 | 否 |
| total_price | decimal(24, 6) | 合计价格，单位：元 | 否 |
| total_product_price | decimal(24, 6) | 合计产品价格，单位：元 | 否 |
| total_tax_price | decimal(24, 6) | 合计税额，单位：元 | 否 |
| discount_percent | decimal(24, 6) | 优惠率，百分比 | 否 |
| discount_price | decimal(24, 6) | 优惠金额，单位：元 | 否 |
| deposit_price | decimal(24, 6) | 定金金额，单位：元 | 否 |
| file_url | varchar(512) | 附件地址 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| out_count | decimal(24, 6) | 销售出库数量 | 否 |
| return_count | decimal(24, 6) | 销售退货数量 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

1. UNIQUE：`no`（no）

### 表名：erp_sale_order_items

**表描述**：ERP 销售订单项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| order_id | bigint | 销售订单编号 | 否 |
| product_id | bigint | 产品编号 | 否 |
| product_unit_id | bigint | 产品单位单位 | 否 |
| product_price | decimal(24, 6) | 产品单价 | 否 |
| count | decimal(24, 6) | 数量 | 否 |
| total_price | decimal(24, 6) | 总价 | 否 |
| tax_percent | decimal(24, 6) | 税率，百分比 | 否 |
| tax_price | decimal(24, 6) | 税额，单位：元 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| out_count | decimal(24, 6) | 销售出库数量 | 否 |
| return_count | decimal(24, 6) | 销售退货数量 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_sale_out

**表描述**：ERP 销售出库表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| no | varchar(255) | 销售出库编号 | 否 |
| status | tinyint | 出库状态 | 否 |
| customer_id | bigint | 客户编号 | 否 |
| account_id | bigint | 结算账户编号 | 否 |
| sale_user_id | bigint | 销售用户编号 | 否 |
| out_time | datetime | 出库时间 | 否 |
| order_id | bigint | 销售订单编号 | 否 |
| order_no | varchar(255) | 销售订单号 | 否 |
| total_count | decimal(24, 6) | 合计数量 | 否 |
| total_price | decimal(24, 6) | 合计价格，单位：元 | 否 |
| receipt_price | decimal(24, 6) | 已收款金额，单位：元 | 否 |
| total_product_price | decimal(24, 6) | 合计产品价格，单位：元 | 否 |
| total_tax_price | decimal(24, 6) | 合计税额，单位：元 | 否 |
| discount_percent | decimal(24, 6) | 优惠率，百分比 | 否 |
| discount_price | decimal(24, 6) | 优惠金额，单位：元 | 否 |
| other_price | decimal(24, 6) | 其它金额，单位：元 | 否 |
| file_url | varchar(512) | 附件地址 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

1. UNIQUE：`no`（no）

### 表名：erp_sale_out_items

**表描述**：ERP 销售出库项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| out_id | bigint | 销售出库编号 | 否 |
| order_item_id | bigint | 销售订单项编号 | 否 |
| warehouse_id | bigint | 仓库编号 | 否 |
| product_id | bigint | 产品编号 | 否 |
| product_unit_id | bigint | 产品单位单位 | 否 |
| product_price | decimal(24, 6) | 产品单价 | 否 |
| count | decimal(24, 6) | 数量 | 否 |
| total_price | decimal(24, 6) | 总价 | 否 |
| tax_percent | decimal(24, 6) | 税率，百分比 | 否 |
| tax_price | decimal(24, 6) | 税额，单位：元 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_sale_return

**表描述**：ERP 销售退货表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| no | varchar(255) | 销售退货编号 | 否 |
| status | tinyint | 退货状态 | 否 |
| customer_id | bigint | 客户编号 | 否 |
| account_id | bigint | 结算账户编号 | 否 |
| sale_user_id | bigint | 销售用户编号 | 否 |
| return_time | datetime | 退货时间 | 否 |
| order_id | bigint | 销售订单编号 | 否 |
| order_no | varchar(255) | 销售订单号 | 否 |
| total_count | decimal(24, 6) | 合计数量 | 否 |
| total_price | decimal(24, 6) | 合计价格，单位：元 | 否 |
| refund_price | decimal(24, 6) | 已退款金额，单位：元 | 否 |
| total_product_price | decimal(24, 6) | 合计产品价格，单位：元 | 否 |
| total_tax_price | decimal(24, 6) | 合计税额，单位：元 | 否 |
| discount_percent | decimal(24, 6) | 优惠率，百分比 | 否 |
| discount_price | decimal(24, 6) | 优惠金额，单位：元 | 否 |
| other_price | decimal(24, 6) | 其它金额，单位：元 | 否 |
| file_url | varchar(512) | 附件地址 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

1. UNIQUE：`no`（no）

### 表名：erp_sale_return_items

**表描述**：ERP 销售退货项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| return_id | bigint | 销售退货编号 | 否 |
| order_item_id | bigint | 销售订单项编号 | 否 |
| warehouse_id | bigint | 仓库编号 | 否 |
| product_id | bigint | 产品编号 | 否 |
| product_unit_id | bigint | 产品单位单位 | 否 |
| product_price | decimal(24, 6) | 产品单价 | 否 |
| count | decimal(24, 6) | 数量 | 否 |
| total_price | decimal(24, 6) | 总价 | 否 |
| tax_percent | decimal(24, 6) | 税率，百分比 | 否 |
| tax_price | decimal(24, 6) | 税额，单位：元 | 否 |
| remark | varchar(1024) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_stock

**表描述**：ERP 产品库存表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| product_id | bigint | 产品编号 | 否 |
| warehouse_id | bigint | 仓库编号 | 否 |
| count | decimal(24, 6) | 库存数量 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_stock_check

**表描述**：ERP 库存盘点单表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 盘点编号 | 是 |
| no | varchar(255) | 盘点单号 | 否 |
| check_time | datetime | 盘点时间 | 否 |
| total_count | decimal(24, 6) | 合计数量 | 否 |
| total_price | decimal(24, 6) | 合计金额，单位：元 | 否 |
| status | tinyint | 状态 | 否 |
| remark | varchar(255) | 备注 | 否 |
| file_url | varchar(255) | 附件 URL | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_stock_check_item

**表描述**：ERP 库存盘点项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 盘点项编号 | 是 |
| check_id | bigint | 盘点编号 | 否 |
| warehouse_id | bigint | 仓库编号 | 否 |
| product_id | bigint | 产品编号 | 否 |
| product_unit_id | bigint | 产品单位编号 | 否 |
| product_price | decimal(24, 6) | 产品单价 | 否 |
| stock_count | decimal(24, 6) | 账面数量（当前库存） | 否 |
| actual_count | decimal(24, 6) | 实际数量（实际库存） | 否 |
| count | decimal(24, 6) | 盈亏数量 | 否 |
| total_price | decimal(24, 6) | 合计金额，单位：元 | 否 |
| remark | varchar(255) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_stock_in

**表描述**：ERP 其它入库单表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 入库编号 | 是 |
| no | varchar(255) | 入库单号 | 否 |
| supplier_id | bigint | 供应商编号 | 否 |
| in_time | datetime | 入库时间 | 否 |
| total_count | decimal(24, 6) | 合计数量 | 否 |
| total_price | decimal(24, 6) | 合计金额，单位：元 | 否 |
| status | tinyint | 状态 | 否 |
| remark | varchar(255) | 备注 | 否 |
| file_url | varchar(255) | 附件 URL | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_stock_in_item

**表描述**：ERP 其它入库单项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 入库项编号 | 是 |
| in_id | bigint | 入库编号 | 否 |
| warehouse_id | bigint | 仓库编号 | 否 |
| product_id | bigint | 产品编号 | 否 |
| product_unit_id | bigint | 产品单位编号 | 否 |
| product_price | decimal(24, 6) | 产品单价 | 否 |
| count | decimal(24, 6) | 产品数量 | 否 |
| total_price | decimal(24, 6) | 合计金额，单位：元 | 否 |
| remark | varchar(255) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_stock_move

**表描述**：ERP 库存调拨单表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 调拨编号 | 是 |
| no | varchar(255) | 调拨单号 | 否 |
| move_time | datetime | 调拨时间 | 否 |
| total_count | decimal(24, 6) | 合计数量 | 否 |
| total_price | decimal(24, 6) | 合计金额，单位：元 | 否 |
| status | tinyint | 状态 | 否 |
| remark | varchar(255) | 备注 | 否 |
| file_url | varchar(255) | 附件 URL | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_stock_move_item

**表描述**：ERP 库存调拨项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 调拨项编号 | 是 |
| move_id | bigint | 调拨编号 | 否 |
| from_warehouse_id | bigint | 调出仓库编号 | 否 |
| to_warehouse_id | bigint | 调入仓库编号 | 否 |
| product_id | bigint | 产品编号 | 否 |
| product_unit_id | bigint | 产品单位编号 | 否 |
| product_price | decimal(24, 6) | 产品单价 | 否 |
| count | decimal(24, 6) | 产品数量 | 否 |
| total_price | decimal(24, 6) | 合计金额，单位：元 | 否 |
| remark | varchar(255) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_stock_out

**表描述**：ERP 其它入库单表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 出库编号 | 是 |
| no | varchar(255) | 出库单号 | 否 |
| customer_id | bigint | 客户编号 | 否 |
| out_time | datetime | 出库时间 | 否 |
| total_count | decimal(24, 6) | 合计数量 | 否 |
| total_price | decimal(24, 6) | 合计金额，单位：元 | 否 |
| status | tinyint | 状态 | 否 |
| remark | varchar(255) | 备注 | 否 |
| file_url | varchar(255) | 附件 URL | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_stock_out_item

**表描述**：ERP 其它出库单项表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 出库项编号 | 是 |
| out_id | bigint | 出库编号 | 否 |
| warehouse_id | bigint | 仓库编号 | 否 |
| product_id | bigint | 产品编号 | 否 |
| product_unit_id | bigint | 产品单位编号 | 否 |
| product_price | decimal(24, 6) | 产品单价 | 否 |
| count | decimal(24, 6) | 产品数量 | 否 |
| total_price | decimal(24, 6) | 合计金额，单位：元 | 否 |
| remark | varchar(255) | 备注 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_stock_record

**表描述**：ERP 产品库存明细表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 编号 | 是 |
| product_id | bigint | 产品编号 | 否 |
| warehouse_id | bigint | 仓库编号 | 否 |
| count | decimal(24, 6) | 出入库数量 | 否 |
| total_count | decimal(24, 6) | 总库存量 | 否 |
| biz_type | tinyint | 业务类型 | 否 |
| biz_id | bigint | 业务编号 | 否 |
| biz_item_id | bigint | 业务项编号 | 否 |
| biz_no | varchar(255) | 业务单号 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_supplier

**表描述**：ERP 供应商表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 供应商编号 | 是 |
| name | varchar(255) | 供应商名称 | 否 |
| contact | varchar(100) | 联系人 | 否 |
| mobile | varchar(30) | 手机号码 | 否 |
| telephone | varchar(30) | 联系电话 | 否 |
| email | varchar(50) | 电子邮箱 | 否 |
| fax | varchar(30) | 传真 | 否 |
| remark | varchar(255) | 备注 | 否 |
| status | tinyint | 开启状态 | 否 |
| sort | int | 排序 | 否 |
| tax_no | varchar(50) | 纳税人识别号 | 否 |
| tax_percent | decimal(24, 6) | 税率 | 否 |
| bank_name | varchar(50) | 开户行 | 否 |
| bank_account | varchar(50) | 开户账号 | 否 |
| bank_address | varchar(50) | 开户地址 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

### 表名：erp_warehouse

**表描述**：ERP 仓库表

#### 表结构

| 列名 | 数据类型 | 中文描述 | 是否主键 |
|------|----------|----------|----------|
| id | bigint | 仓库编号 | 是 |
| name | varchar(20) | 仓库名称 | 否 |
| address | varchar(50) | 仓库地址 | 否 |
| sort | bigint | 排序 | 否 |
| remark | varchar(100) | 备注 | 否 |
| principal | varchar(20) | 负责人 | 否 |
| warehouse_price | decimal(24, 6) | 仓储费，单位：元 | 否 |
| truckage_price | decimal(24, 6) | 搬运费，单位：元 | 否 |
| status | tinyint | 开启状态 | 否 |
| default_status | bit(1) | 是否默认 | 否 |
| creator | varchar(64) | 创建者 | 否 |
| create_time | datetime | 创建时间 | 否 |
| updater | varchar(64) | 更新者 | 否 |
| update_time | datetime | 更新时间 | 否 |
| deleted | bit(1) | 是否删除 | 否 |
| tenant_id | bigint | 租户编号 | 否 |

#### 主键

- `id`

#### 索引

- 无

