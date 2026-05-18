-- ----------------------------
-- 产品入库单主表
-- ----------------------------
DROP TABLE IF EXISTS `zn_wms_product_in`;
CREATE TABLE `zn_wms_product_in` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` bigint NOT NULL DEFAULT '1' COMMENT '租户编号',
  `in_no` varchar(50) NOT NULL COMMENT '入库单号',
  `project_id` bigint DEFAULT '0' COMMENT '所属项目ID',
  `project_name` varchar(100) DEFAULT NULL COMMENT '所属项目名称',
  `project_code` varchar(50) DEFAULT NULL COMMENT '所属项目编号',
  `in_type` int NOT NULL COMMENT '入库类型：1-采购入库 2-生产入库 3-退货入库',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态：0-草稿 1-已确认 2-已作废',
  `in_time` datetime DEFAULT NULL COMMENT '入库日期',
  `apply_user` varchar(50) DEFAULT NULL COMMENT '申请人',
  `confirm_user` varchar(50) DEFAULT NULL COMMENT '确认人',
  `confirm_time` datetime DEFAULT NULL COMMENT '确认时间',
  `confirm_remark` varchar(500) DEFAULT NULL COMMENT '确认备注',
  `total_amount` decimal(18,2) DEFAULT NULL COMMENT '总金额',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `unique_id` varchar(100) DEFAULT NULL COMMENT '唯一标识',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_in_no` (`in_no`),
  KEY `idx_tenant_id` (`tenant_id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_status` (`status`),
  KEY `idx_in_time` (`in_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='产品入库单主表';

-- ----------------------------
-- 产品入库单明细表
-- ----------------------------
DROP TABLE IF EXISTS `zn_wms_product_in_item`;
CREATE TABLE `zn_wms_product_in_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` bigint NOT NULL DEFAULT '1' COMMENT '租户编号',
  `in_id` bigint NOT NULL COMMENT '入库单ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `product_name` varchar(100) NOT NULL COMMENT '产品名称',
  `spec1` varchar(50) DEFAULT NULL COMMENT '规格1',
  `spec2` varchar(50) DEFAULT NULL COMMENT '规格2',
  `spec3` varchar(50) DEFAULT NULL COMMENT '规格3',
  `unit_name` varchar(20) DEFAULT NULL COMMENT '单位名称',
  `in_qty` decimal(18,3) NOT NULL COMMENT '入库数量',
  `unit_price` decimal(18,2) DEFAULT NULL COMMENT '单价',
  `total_price` decimal(18,2) DEFAULT NULL COMMENT '总金额',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `unique_id` varchar(100) DEFAULT NULL COMMENT '唯一标识',
  PRIMARY KEY (`id`),
  KEY `idx_in_id` (`in_id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='产品入库单明细表';

-- ----------------------------
-- 菜单SQL（供系统管理员执行）
-- ----------------------------
-- system_menu 表字段：
-- id, name, permission, type, sort, parent_id, path, icon, component, 
-- component_name, status, visible, keep_alive, always_show, create_time, update_time, creator, updater, deleted

-- 菜单结构：
-- 产品库管理
--   ├── 产品列表
--   └── 产品入库（父菜单）
--         └── 产品入库列表（页面）
--              ├── 查询按钮
--              ├── 新增按钮
--              ├── 修改按钮
--              ├── 删除按钮
--              ├── 导出按钮
--              ├── 确认按钮
--              └── 作废按钮

-- 执行步骤：
-- 1. 查询产品库管理的菜单ID
-- SELECT id FROM system_menu WHERE name = '产品库管理' AND deleted = 0;
-- 假设查询结果为 XX

-- 2. 查询产品列表的菜单ID（获取其sort值）
-- SELECT id, sort FROM system_menu WHERE name = '产品列表' AND deleted = 0;
-- 假设sort为 200，则产品入库父菜单 sort 设为 210

-- 3. 插入产品入库父菜单（将 XX 替换为产品库管理的ID，YY 替换为sort值）
-- INSERT INTO system_menu (
--   name, permission, type, sort, parent_id, path, icon, visible, keep_alive, always_show,
--   status, creator, create_time, updater, update_time
-- ) VALUES (
--   '产品入库', 'wms:productIn:list', 2, 210, XX, '/wms/product/product-in', 'ep:upload',
--   0, 0, 0, 0, 'admin', NOW(), 'admin', NOW()
-- );

-- 4. 查询产品入库父菜单ID
-- SELECT id FROM system_menu WHERE name = '产品入库' AND deleted = 0;
-- 假设查询结果为 ZZ

-- 5. 插入产品入库列表页面
-- INSERT INTO system_menu (
--   name, permission, type, sort, parent_id, path, icon, component, visible, keep_alive, always_show,
--   status, creator, create_time, updater, update_time
-- ) VALUES (
--   '产品入库列表', 'wms:productIn:list', 2, 1, ZZ, '/wms/product/product-in/index', 'ep:list',
--   'wms/productIn/index', 0, 0, 0, 0, 'admin', NOW(), 'admin', NOW()
-- );

-- 6. 查询产品入库列表菜单ID
-- SELECT id FROM system_menu WHERE name = '产品入库列表' AND deleted = 0;
-- 假设查询结果为 AA

-- 7. 批量插入按钮权限（将 AA 替换为产品入库列表的菜单ID）
-- INSERT INTO system_menu (name, permission, type, sort, parent_id, status, creator, create_time, updater, update_time) VALUES
-- ('产品入库查询', 'wms:productIn:query', 3, 1, AA, 0, 'admin', NOW(), 'admin', NOW()),
-- ('产品入库新增', 'wms:productIn:create', 3, 2, AA, 0, 'admin', NOW(), 'admin', NOW()),
-- ('产品入库修改', 'wms:productIn:update', 3, 3, AA, 0, 'admin', NOW(), 'admin', NOW()),
-- ('产品入库删除', 'wms:productIn:delete', 3, 4, AA, 0, 'admin', NOW(), 'admin', NOW()),
-- ('产品入库导出', 'wms:productIn:export', 3, 5, AA, 0, 'admin', NOW(), 'admin', NOW()),
-- ('产品入库确认', 'wms:productIn:confirm', 3, 6, AA, 0, 'admin', NOW(), 'admin', NOW()),
-- ('产品入库作废', 'wms:productIn:cancel', 3, 7, AA, 0, 'admin', NOW(), 'admin', NOW());
