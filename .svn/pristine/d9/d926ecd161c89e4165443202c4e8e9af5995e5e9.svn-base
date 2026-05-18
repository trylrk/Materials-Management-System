-- =========================
-- 华鼎物资管理（WMS）- 最新脚本
-- =========================

-- ----------------------------
-- 1. 单位表 zn_wms_unit
-- ----------------------------
CREATE TABLE IF NOT EXISTS `zn_wms_unit` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) NOT NULL COMMENT '单位名称',
  `short_name` varchar(20) DEFAULT NULL COMMENT '单位简称',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用,1-启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '逻辑删除(0-否,1-是)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_name` (`tenant_id`,`name`),
  KEY `idx_tenant_status` (`tenant_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='单位表';

-- ----------------------------
-- 2. 项目表 zn_wms_project
-- ----------------------------
CREATE TABLE IF NOT EXISTS `zn_wms_project` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '项目名称',
  `code` varchar(50) NOT NULL COMMENT '项目编号',
  `manager_name` varchar(50) NOT NULL COMMENT '项目负责人',
  `manager_phone` varchar(20) NOT NULL COMMENT '联系电话',
  `project_status` tinyint NOT NULL DEFAULT 0 COMMENT '项目状态(0-进行中,1-已结束)',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用,1-启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '逻辑删除(0-否,1-是)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_name` (`tenant_id`,`name`),
  UNIQUE KEY `uk_tenant_code` (`tenant_id`,`code`),
  KEY `idx_tenant_project_status` (`tenant_id`,`project_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目表';

-- ----------------------------
-- 3. 菜单：物资管理 -> 基础设置 -> 单位管理；物资管理 -> 项目管理 -> 项目列表
-- ----------------------------
BEGIN;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '物资管理', '', 1, 30, 0, '/wms', 'ep:box', NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `name` = '物资管理' AND `parent_id` = 0 AND `deleted` = b'0');
SELECT @wms_menu_id := `id` FROM `system_menu`
WHERE `name` = '物资管理' AND `parent_id` = 0 AND `deleted` = b'0'
ORDER BY `id` DESC LIMIT 1;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '基础设置', '', 1, 1, @wms_menu_id, 'base-setting', 'ep:setting', NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `name` = '基础设置' AND `parent_id` = @wms_menu_id AND `type` = 1 AND `deleted` = b'0');
SELECT @wms_base_setting_id := `id` FROM `system_menu`
WHERE `name` = '基础设置' AND `parent_id` = @wms_menu_id AND `type` = 1 AND `deleted` = b'0'
ORDER BY `id` DESC LIMIT 1;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '单位管理', 'wms:unit:list', 2, 1, @wms_base_setting_id, 'unit', 'ep:scale-to-original', 'wms/unit/index', 'WmsUnit', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:unit:list' AND `deleted` = b'0');
SELECT @wms_unit_menu_id := `id` FROM `system_menu`
WHERE `permission` = 'wms:unit:list' AND `deleted` = b'0'
ORDER BY `id` DESC LIMIT 1;
UPDATE `system_menu`
SET `name` = '单位管理', `parent_id` = @wms_base_setting_id, `path` = 'unit', `component` = 'wms/unit/index', `component_name` = 'WmsUnit'
WHERE `id` = @wms_unit_menu_id;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '单位查询', 'wms:unit:query', 3, 1, @wms_unit_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:unit:query' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '单位新增', 'wms:unit:create', 3, 2, @wms_unit_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:unit:create' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '单位修改', 'wms:unit:update', 3, 3, @wms_unit_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:unit:update' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '单位删除', 'wms:unit:delete', 3, 4, @wms_unit_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:unit:delete' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '单位导出', 'wms:unit:export', 3, 5, @wms_unit_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:unit:export' AND `deleted` = b'0');
UPDATE `system_menu` SET `parent_id` = @wms_unit_menu_id WHERE `permission` IN ('wms:unit:query','wms:unit:create','wms:unit:update','wms:unit:delete','wms:unit:export') AND `deleted` = b'0';

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '项目管理', '', 1, 2, @wms_menu_id, 'project-manage', 'ep:folder-opened', NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `name` = '项目管理' AND `parent_id` = @wms_menu_id AND `type` = 1 AND `deleted` = b'0');
SELECT @wms_project_dir_id := `id` FROM `system_menu`
WHERE `name` = '项目管理' AND `parent_id` = @wms_menu_id AND `type` = 1 AND `deleted` = b'0'
ORDER BY `id` DESC LIMIT 1;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '项目列表', 'wms:project:list', 2, 1, @wms_project_dir_id, 'project', 'ep:folder-opened', 'wms/project/index', 'WmsProject', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:project:list' AND `deleted` = b'0');
SELECT @wms_project_list_menu_id := `id` FROM `system_menu`
WHERE `permission` = 'wms:project:list' AND `deleted` = b'0'
ORDER BY `id` DESC LIMIT 1;
UPDATE `system_menu`
SET `name` = '项目列表', `parent_id` = @wms_project_dir_id, `path` = 'project', `component` = 'wms/project/index', `component_name` = 'WmsProject'
WHERE `id` = @wms_project_list_menu_id;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '项目查询', 'wms:project:query', 3, 1, @wms_project_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:project:query' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '项目新增', 'wms:project:create', 3, 2, @wms_project_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:project:create' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '项目修改', 'wms:project:update', 3, 3, @wms_project_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:project:update' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '项目删除', 'wms:project:delete', 3, 4, @wms_project_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:project:delete' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '项目结束', 'wms:project:finish', 3, 5, @wms_project_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:project:finish' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '项目导出', 'wms:project:export', 3, 6, @wms_project_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:project:export' AND `deleted` = b'0');
UPDATE `system_menu` SET `parent_id` = @wms_project_list_menu_id WHERE `permission` IN ('wms:project:query','wms:project:create','wms:project:update','wms:project:delete','wms:project:finish','wms:project:export') AND `deleted` = b'0';

-- ----------------------------
-- 3. 产品表 zn_wms_product
-- ----------------------------
CREATE TABLE IF NOT EXISTS `zn_wms_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '产品名称',
  `unit_id` bigint NOT NULL COMMENT '单位ID',
  `spec1` varchar(50) DEFAULT NULL COMMENT '规格1',
  `spec2` varchar(50) DEFAULT NULL COMMENT '规格2',
  `spec3` varchar(50) DEFAULT NULL COMMENT '规格3',
  `picture` varchar(500) DEFAULT NULL COMMENT '产品图片',
  `total_stock` decimal(18,3) NOT NULL DEFAULT 0.000 COMMENT '总库存数量',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0-禁用,1-启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '逻辑删除(0-否,1-是)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_name` (`tenant_id`,`name`),
  KEY `idx_tenant_status` (`tenant_id`,`status`),
  KEY `idx_unit_id` (`unit_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='产品表';

-- ----------------------------
-- 4. 产品库存明细表 zn_wms_product_stock
-- ----------------------------
CREATE TABLE IF NOT EXISTS `zn_wms_product_stock` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `project_id` bigint NOT NULL DEFAULT 0 COMMENT '项目ID(0表示未分配)',
  `stock_qty` decimal(18,3) NOT NULL DEFAULT 0.000 COMMENT '库存数量',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '逻辑删除(0-否,1-是)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_project` (`product_id`,`project_id`),
  KEY `idx_tenant_product` (`tenant_id`,`product_id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='产品库存明细表';

-- ----------------------------
-- 5. 产品-材料BOM关系表 zn_wms_product_material
-- ----------------------------
CREATE TABLE IF NOT EXISTS `zn_wms_product_material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `material_id` bigint NOT NULL COMMENT '材料ID',
  `unit_id` bigint NOT NULL COMMENT '材料单位ID',
  `unit_qty` decimal(12,3) NOT NULL COMMENT '单品用量',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '逻辑删除(0-否,1-是)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_material` (`product_id`,`material_id`),
  KEY `idx_tenant_product` (`tenant_id`,`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='产品-材料BOM关系表';

-- ----------------------------
-- 6. 菜单：物资管理 -> 产品库管理 -> 产品列表
-- ----------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品库管理', '', 1, 3, @wms_menu_id, 'product-manage', 'ep:goods', NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `name` = '产品库管理' AND `parent_id` = @wms_menu_id AND `type` = 1 AND `deleted` = b'0');
SELECT @wms_product_dir_id := `id` FROM `system_menu`
WHERE `name` = '产品库管理' AND `parent_id` = @wms_menu_id AND `type` = 1 AND `deleted` = b'0'
ORDER BY `id` DESC LIMIT 1;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品列表', 'wms:product:list', 2, 1, @wms_product_dir_id, 'product', 'ep:goods', 'wms/product/index', 'WmsProduct', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:product:list' AND `deleted` = b'0');
SELECT @wms_product_list_menu_id := `id` FROM `system_menu`
WHERE `permission` = 'wms:product:list' AND `deleted` = b'0'
ORDER BY `id` DESC LIMIT 1;
UPDATE `system_menu`
SET `name` = '产品列表', `parent_id` = @wms_product_dir_id, `path` = 'product', `component` = 'wms/product/index', `component_name` = 'WmsProduct'
WHERE `id` = @wms_product_list_menu_id;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品查询', 'wms:product:query', 3, 1, @wms_product_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:product:query' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品新增', 'wms:product:create', 3, 2, @wms_product_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:product:create' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品修改', 'wms:product:update', 3, 3, @wms_product_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:product:update' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品删除', 'wms:product:delete', 3, 4, @wms_product_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:product:delete' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品导出', 'wms:product:export', 3, 5, @wms_product_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:product:export' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '分配库存', 'wms:product:transfer', 3, 6, @wms_product_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:product:transfer' AND `deleted` = b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'BOM维护', 'wms:product:bom', 3, 7, @wms_product_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:product:bom' AND `deleted` = b'0');
UPDATE `system_menu` SET `parent_id` = @wms_product_list_menu_id WHERE `permission` IN ('wms:product:query','wms:product:create','wms:product:update','wms:product:delete','wms:product:export','wms:product:transfer','wms:product:bom') AND `deleted` = b'0';

COMMIT;

-- ----------------------------
-- 7. 产品入库单主表 zn_wms_product_in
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
-- 8. 产品入库单明细表 zn_wms_product_in_item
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
-- 9. 菜单：物资管理 -> 产品入库
-- ----------------------------
BEGIN;

-- 创建"产品入库"目录菜单（与产品库管理同级）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品入库', 'wms:productIn:list', 2, 4, @wms_menu_id, 'productIn', 'ep:download', 'wms/productIn/index', 'WmsProductIn', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productIn:list' AND `deleted` = b'0')
AND @wms_menu_id > 0;

SELECT @wms_product_in_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `permission` = 'wms:productIn:list' AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 产品入库按钮权限
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品入库查询', 'wms:productIn:query', 3, 1, @wms_product_in_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productIn:query' AND `deleted` = b'0')
AND @wms_product_in_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品入库新增', 'wms:productIn:create', 3, 2, @wms_product_in_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productIn:create' AND `deleted` = b'0')
AND @wms_product_in_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品入库修改', 'wms:productIn:update', 3, 3, @wms_product_in_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productIn:update' AND `deleted` = b'0')
AND @wms_product_in_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品入库删除', 'wms:productIn:delete', 3, 4, @wms_product_in_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productIn:delete' AND `deleted` = b'0')
AND @wms_product_in_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品入库导出', 'wms:productIn:export', 3, 5, @wms_product_in_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productIn:export' AND `deleted` = b'0')
AND @wms_product_in_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品入库确认', 'wms:productIn:confirm', 3, 6, @wms_product_in_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productIn:confirm' AND `deleted` = b'0')
AND @wms_product_in_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品入库作废', 'wms:productIn:cancel', 3, 7, @wms_product_in_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productIn:cancel' AND `deleted` = b'0')
AND @wms_product_in_menu_id > 0;

UPDATE `system_menu` SET `parent_id` = @wms_product_in_menu_id WHERE `permission` IN ('wms:productIn:query','wms:productIn:create','wms:productIn:update','wms:productIn:delete','wms:productIn:export','wms:productIn:confirm','wms:productIn:cancel') AND `deleted` = b'0';

COMMIT;

-- ----------------------------
-- 10. 产品盘点单主表 zn_wms_product_check
-- ----------------------------
CREATE TABLE IF NOT EXISTS `zn_wms_product_check` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `check_no` varchar(50) NOT NULL COMMENT '盘点单号',
  `check_date` datetime NOT NULL COMMENT '盘点日期',
  `project_id` bigint NOT NULL DEFAULT '0' COMMENT '项目ID(0-未分配)',
  `biz_status` tinyint NOT NULL DEFAULT '0' COMMENT '业务状态(0-草稿,1-已确认,2-已作废)',
  `confirm_time` datetime DEFAULT NULL COMMENT '确认时间',
  `cancel_time` datetime DEFAULT NULL COMMENT '作废时间',
  `cancel_reason` varchar(200) DEFAULT NULL COMMENT '作废原因',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_check_no` (`tenant_id`,`check_no`),
  KEY `idx_tenant_status` (`tenant_id`,`biz_status`,`check_date`),
  KEY `idx_tenant_project` (`tenant_id`,`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='产品盘点单主表';

-- ----------------------------
-- 11. 产品盘点单明细表 zn_wms_product_check_item
-- ----------------------------
CREATE TABLE IF NOT EXISTS `zn_wms_product_check_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `check_id` bigint NOT NULL COMMENT '盘点单ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `book_qty` decimal(18,3) NOT NULL COMMENT '账面库存',
  `actual_qty` decimal(18,3) NOT NULL COMMENT '实际库存',
  `delta_qty` decimal(18,3) NOT NULL COMMENT '差异(实际-账面)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_check` (`tenant_id`,`check_id`),
  KEY `idx_tenant_product` (`tenant_id`,`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='产品盘点单明细';

-- ----------------------------
-- 12. 菜单：物资管理 -> 产品盘点
-- ----------------------------
BEGIN;

-- 创建"产品盘点"菜单（与产品库管理、产品入库同级）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品盘点', 'wms:productCheck:list', 2, 5, @wms_menu_id, 'productCheck', 'ep:document-checked', 'wms/productCheck/index', 'WmsProductCheck', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productCheck:list' AND `deleted` = b'0')
AND @wms_menu_id > 0;

-- 获取产品盘点菜单ID
SELECT @product_check_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `permission` = 'wms:productCheck:list' AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 产品盘点按钮权限
-- 查询按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品盘点查询', 'wms:productCheck:query', 3, 1, @product_check_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productCheck:query' AND `deleted` = b'0')
AND @product_check_menu_id > 0;

-- 新增按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品盘点新增', 'wms:productCheck:create', 3, 2, @product_check_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productCheck:create' AND `deleted` = b'0')
AND @product_check_menu_id > 0;

-- 修改按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品盘点修改', 'wms:productCheck:update', 3, 3, @product_check_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productCheck:update' AND `deleted` = b'0')
AND @product_check_menu_id > 0;

-- 删除按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品盘点删除', 'wms:productCheck:delete', 3, 4, @product_check_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productCheck:delete' AND `deleted` = b'0')
AND @product_check_menu_id > 0;

-- 导出按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品盘点导出', 'wms:productCheck:export', 3, 5, @product_check_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productCheck:export' AND `deleted` = b'0')
AND @product_check_menu_id > 0;

-- 确认按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品盘点确认', 'wms:productCheck:confirm', 3, 6, @product_check_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productCheck:confirm' AND `deleted` = b'0')
AND @product_check_menu_id > 0;

-- 作废按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品盘点作废', 'wms:productCheck:cancel', 3, 7, @product_check_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productCheck:cancel' AND `deleted` = b'0')
AND @product_check_menu_id > 0;

UPDATE `system_menu` SET `parent_id` = @product_check_menu_id WHERE `permission` IN ('wms:productCheck:query','wms:productCheck:create','wms:productCheck:update','wms:productCheck:delete','wms:productCheck:export','wms:productCheck:confirm','wms:productCheck:cancel') AND `deleted` = b'0';

COMMIT;

-- ----------------------------
-- 13. 为超级管理员角色分配产品入库和产品盘点权限
-- ----------------------------
BEGIN;
SELECT @admin_role_id := id FROM `system_role` WHERE `code` = 'super_admin' AND `deleted` = b'0' LIMIT 1;

INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @admin_role_id, `id`, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM `system_menu`
WHERE `deleted` = b'0'
  AND (`permission` LIKE 'wms:productIn:%' OR `permission` LIKE 'wms:productCheck:%');

COMMIT;

-- ----------------------------
-- 14. 材料表 zn_wms_material
-- ----------------------------
CREATE TABLE IF NOT EXISTS `zn_wms_material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '材料名称',
  `material_type` tinyint NOT NULL COMMENT '材料类型(1-主材,2-辅材)',
  `spec1` varchar(100) DEFAULT NULL COMMENT '规格1',
  `spec2` varchar(100) DEFAULT NULL COMMENT '规格2',
  `spec3` varchar(100) DEFAULT NULL COMMENT '规格3',
  `unit_id` bigint NOT NULL COMMENT '单位ID',
  `image_url` varchar(255) DEFAULT NULL COMMENT '图片URL',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_name` (`tenant_id`,`name`),
  KEY `idx_tenant_type` (`tenant_id`,`material_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='材料表';

-- ----------------------------
-- 15. 材料库存表 zn_wms_material_stock
-- ----------------------------
CREATE TABLE IF NOT EXISTS `zn_wms_material_stock` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `material_id` bigint NOT NULL COMMENT '材料ID',
  `stock_qty` decimal(18,3) NOT NULL DEFAULT '0.000' COMMENT '库存数量',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_material` (`tenant_id`,`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='材料库存';

-- ----------------------------
-- 16. 菜单：物资管理 -> 材料库管理 -> 材料列表
-- ----------------------------
BEGIN;

-- 创建"材料库管理"目录菜单（与产品库管理同级）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '材料库管理', '', 1, 6, @wms_menu_id, 'material-manage', 'ep:files', NULL, NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `name` = '材料库管理' AND `parent_id` = @wms_menu_id AND `type` = 1 AND `deleted` = b'0')
AND @wms_menu_id > 0;

SELECT @wms_material_dir_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `name` = '材料库管理' AND `parent_id` = @wms_menu_id AND `type` = 1 AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 创建"材料列表"页面菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '材料列表', 'wms:material:list', 2, 1, @wms_material_dir_id, 'material', 'ep:files', 'wms/material/index', 'WmsMaterial', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:material:list' AND `deleted` = b'0')
AND @wms_material_dir_id > 0;

SELECT @wms_material_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `permission` = 'wms:material:list' AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 材料按钮权限
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '材料查询', 'wms:material:query', 3, 1, @wms_material_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:material:query' AND `deleted` = b'0')
AND @wms_material_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '材料新增', 'wms:material:create', 3, 2, @wms_material_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:material:create' AND `deleted` = b'0')
AND @wms_material_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '材料修改', 'wms:material:update', 3, 3, @wms_material_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:material:update' AND `deleted` = b'0')
AND @wms_material_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '材料删除', 'wms:material:delete', 3, 4, @wms_material_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:material:delete' AND `deleted` = b'0')
AND @wms_material_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '材料导出', 'wms:material:export', 3, 5, @wms_material_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:material:export' AND `deleted` = b'0')
AND @wms_material_menu_id > 0;

UPDATE `system_menu` SET `parent_id` = @wms_material_menu_id WHERE `permission` IN ('wms:material:query','wms:material:create','wms:material:update','wms:material:delete','wms:material:export') AND `deleted` = b'0';

COMMIT;

-- ----------------------------
-- 17. 为超级管理员角色分配材料管理权限
-- ----------------------------
BEGIN;
SELECT @admin_role_id := id FROM `system_role` WHERE `code` = 'super_admin' AND `deleted` = b'0' LIMIT 1;

INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @admin_role_id, `id`, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM `system_menu`
WHERE `deleted` = b'0'
  AND `permission` LIKE 'wms:material:%';

COMMIT;

CREATE TABLE `zn_wms_material_in` (
                                      `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                      `in_no` varchar(50) NOT NULL COMMENT '入库单号',
                                      `in_date` datetime NOT NULL COMMENT '入库日期',
                                      `biz_status` tinyint NOT NULL DEFAULT '0' COMMENT '业务状态(0-草稿,1-已确认,2-已作废)',
                                      `confirm_time` datetime DEFAULT NULL COMMENT '确认时间',
                                      `cancel_time` datetime DEFAULT NULL COMMENT '作废时间',
                                      `cancel_reason` varchar(200) DEFAULT NULL COMMENT '作废原因',
                                      `tenant_id` bigint NOT NULL COMMENT '租户ID',
                                      `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
                                      `remark` varchar(500) DEFAULT NULL COMMENT '备注',
                                      `creator` varchar(64) DEFAULT '' COMMENT '创建人',
                                      `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                      `updater` varchar(64) DEFAULT '' COMMENT '更新人',
                                      `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                      `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
                                      PRIMARY KEY (`id`),
                                      UNIQUE KEY `uk_tenant_in_no` (`tenant_id`,`in_no`),
                                      KEY `idx_tenant_status` (`tenant_id`,`biz_status`,`in_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='材料入库单主表';


CREATE TABLE `zn_wms_material_in_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `in_id` bigint NOT NULL COMMENT '入库单ID',
  `material_id` bigint NOT NULL COMMENT '材料ID',
  `in_qty` decimal(18,3) NOT NULL COMMENT '入库数量',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_in` (`tenant_id`,`in_id`),
  KEY `idx_tenant_material` (`tenant_id`,`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='材料入库单明细';

-- ----------------------------
-- 库存流水（统一记录）
-- ----------------------------
CREATE TABLE `zn_wms_stock_record` (
                                       `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                       `item_type` varchar(20) NOT NULL COMMENT '物资类型(product/material/tool)',
                                       `item_id` bigint NOT NULL COMMENT '物资ID',
                                       `project_id` bigint NOT NULL DEFAULT '0' COMMENT '项目ID(产品使用;0表示未分配/非项目维度)',
                                       `change_qty` decimal(18,3) NOT NULL COMMENT '变更数量(正入负出)',
                                       `before_qty` decimal(18,3) NOT NULL COMMENT '变更前数量',
                                       `after_qty` decimal(18,3) NOT NULL COMMENT '变更后数量',
                                       `biz_type` varchar(50) NOT NULL COMMENT '业务类型',
                                       `biz_id` bigint DEFAULT NULL COMMENT '业务ID',
                                       `biz_no` varchar(50) DEFAULT NULL COMMENT '业务单号',
                                       `occur_time` datetime NOT NULL COMMENT '发生时间',
                                       `tenant_id` bigint NOT NULL COMMENT '租户ID',
                                       `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
                                       `remark` varchar(500) DEFAULT NULL COMMENT '备注',
                                       `creator` varchar(64) DEFAULT '' COMMENT '创建人',
                                       `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                       `updater` varchar(64) DEFAULT '' COMMENT '更新人',
                                       `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                       `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
                                       PRIMARY KEY (`id`),
                                       KEY `idx_tenant_item` (`tenant_id`,`item_type`,`item_id`),
                                       KEY `idx_tenant_project` (`tenant_id`,`project_id`),
                                       KEY `idx_tenant_biz` (`tenant_id`,`biz_type`,`biz_id`),
                                       KEY `idx_tenant_occur` (`tenant_id`,`occur_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='库存流水';


-- ----------------------------
-- 菜单配置：材料入库
-- ----------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
SELECT '材料入库', 'wms:materialIn:list', 2, 2, id, 'material-in', 'ep:download', 'wms/materialIn/index', NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0 
FROM `system_menu` WHERE `name` = '材料库管理' AND `deleted` = 0 LIMIT 1;

SET @materialInMenuId = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES 
('材料入库查询', 'wms:materialIn:query', 3, 1, @materialInMenuId, '', '', '', NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
('材料入库新增', 'wms:materialIn:create', 3, 2, @materialInMenuId, '', '', '', NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
('材料入库修改', 'wms:materialIn:update', 3, 3, @materialInMenuId, '', '', '', NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
('材料入库删除', 'wms:materialIn:delete', 3, 4, @materialInMenuId, '', '', '', NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
('材料入库导出', 'wms:materialIn:export', 3, 5, @materialInMenuId, '', '', '', NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
('材料入库确认', 'wms:materialIn:confirm', 3, 6, @materialInMenuId, '', '', '', NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
('材料入库作废', 'wms:materialIn:cancel', 3, 7, @materialInMenuId, '', '', '', NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 赋权给超级管理员角色(role_id = 1)
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 1, id, '1', NOW(), '1', NOW(), 0, 1 FROM `system_menu` WHERE `permission` LIKE 'wms:materialIn:%' 
  OR id = @materialInMenuId;

CREATE TABLE `zn_wms_material_out` (
                                       `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                       `out_no` varchar(50) NOT NULL COMMENT '出库单号',
                                       `out_date` datetime NOT NULL COMMENT '出库日期',
                                       `out_mode` tinyint NOT NULL COMMENT '出库方式(1-单独,2-按产品领料)',
                                       `project_id` bigint DEFAULT NULL COMMENT '项目ID(可空，仅用于追溯)',
                                       `biz_status` tinyint NOT NULL DEFAULT '0' COMMENT '业务状态(0-草稿,1-已确认,2-已作废)',
                                       `confirm_time` datetime DEFAULT NULL COMMENT '确认时间',
                                       `cancel_time` datetime DEFAULT NULL COMMENT '作废时间',
                                       `cancel_reason` varchar(200) DEFAULT NULL COMMENT '作废原因',
                                       `tenant_id` bigint NOT NULL COMMENT '租户ID',
                                       `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
                                       `remark` varchar(500) DEFAULT NULL COMMENT '备注',
                                       `creator` varchar(64) DEFAULT '' COMMENT '创建人',
                                       `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                       `updater` varchar(64) DEFAULT '' COMMENT '更新人',
                                       `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                       `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
                                       PRIMARY KEY (`id`),
                                       UNIQUE KEY `uk_tenant_out_no` (`tenant_id`,`out_no`),
                                       KEY `idx_tenant_status` (`tenant_id`,`biz_status`,`out_date`),
                                       KEY `idx_tenant_project` (`tenant_id`,`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='材料出库单主表';


CREATE TABLE `zn_wms_material_out_item` (
                                            `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                            `out_id` bigint NOT NULL COMMENT '出库单ID',
                                            `material_id` bigint NOT NULL COMMENT '材料ID',
                                            `out_qty` decimal(18,3) NOT NULL COMMENT '出库数量',
                                            `remark` varchar(500) DEFAULT NULL COMMENT '备注',
                                            `tenant_id` bigint NOT NULL COMMENT '租户ID',
                                            `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
                                            `creator` varchar(64) DEFAULT '' COMMENT '创建人',
                                            `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                            `updater` varchar(64) DEFAULT '' COMMENT '更新人',
                                            `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                            `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
                                            PRIMARY KEY (`id`),
                                            KEY `idx_tenant_out` (`tenant_id`,`out_id`),
                                            KEY `idx_tenant_material` (`tenant_id`,`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='材料出库单明细';

-- ----------------------------
-- 18. 菜单配置：材料出库
-- ----------------------------
BEGIN;

-- 创建"材料出库"页面菜单（属于材料库管理目录）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '材料出库', 'wms:materialOut:list', 2, 3, id, 'material-out', 'ep:upload', 'wms/materialOut/index', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0
FROM `system_menu` WHERE `name` = '材料库管理' AND `deleted` = 0 LIMIT 1;

SET @materialOutMenuId = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('材料出库查询', 'wms:materialOut:query', 3, 1, @materialOutMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料出库新增', 'wms:materialOut:create', 3, 2, @materialOutMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料出库修改', 'wms:materialOut:update', 3, 3, @materialOutMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料出库删除', 'wms:materialOut:delete', 3, 4, @materialOutMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料出库导出', 'wms:materialOut:export', 3, 5, @materialOutMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料出库确认', 'wms:materialOut:confirm', 3, 6, @materialOutMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料出库作废', 'wms:materialOut:cancel', 3, 7, @materialOutMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0);

-- 将权限分配给超级管理员角色(角色ID假设为1，实际通过code定位更准)
SELECT @super_admin_role_id := id FROM `system_role` WHERE `code` = 'super_admin' AND `deleted` = 0 LIMIT 1;
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @super_admin_role_id, id, 'admin', NOW(), 'admin', NOW(), 0, 1 FROM `system_menu` WHERE `permission` LIKE 'wms:materialOut:%'
  OR id = @materialOutMenuId;

COMMIT;


CREATE TABLE `zn_wms_material_check` (
                                         `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                         `check_no` varchar(50) NOT NULL COMMENT '盘点单号',
                                         `check_date` datetime NOT NULL COMMENT '盘点日期',
                                         `biz_status` tinyint NOT NULL DEFAULT '0' COMMENT '业务状态(0-草稿,1-已确认,2-已作废)',
                                         `confirm_time` datetime DEFAULT NULL COMMENT '确认时间',
                                         `cancel_time` datetime DEFAULT NULL COMMENT '作废时间',
                                         `cancel_reason` varchar(200) DEFAULT NULL COMMENT '作废原因',
                                         `tenant_id` bigint NOT NULL COMMENT '租户ID',
                                         `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
                                         `remark` varchar(500) DEFAULT NULL COMMENT '备注',
                                         `creator` varchar(64) DEFAULT '' COMMENT '创建人',
                                         `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                         `updater` varchar(64) DEFAULT '' COMMENT '更新人',
                                         `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                         `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
                                         PRIMARY KEY (`id`),
                                         UNIQUE KEY `uk_tenant_check_no` (`tenant_id`,`check_no`),
                                         KEY `idx_tenant_status` (`tenant_id`,`biz_status`,`check_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='材料盘点单主表';


CREATE TABLE `zn_wms_material_check_item` (
                                              `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                              `check_id` bigint NOT NULL COMMENT '盘点单ID',
                                              `material_id` bigint NOT NULL COMMENT '材料ID',
                                              `book_qty` decimal(18,3) NOT NULL DEFAULT '0.000' COMMENT '账面库存',
                                              `actual_qty` decimal(18,3) NOT NULL DEFAULT '0.000' COMMENT '实际库存',
                                              `delta_qty` decimal(18,3) NOT NULL DEFAULT '0.000' COMMENT '差异(实际-账面)',
                                              `remark` varchar(500) DEFAULT NULL COMMENT '备注',
                                              `tenant_id` bigint NOT NULL COMMENT '租户ID',
                                              `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
                                              `creator` varchar(64) DEFAULT '' COMMENT '创建人',
                                              `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                              `updater` varchar(64) DEFAULT '' COMMENT '更新人',
                                              `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                              `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
                                              PRIMARY KEY (`id`),
                                              KEY `idx_tenant_check` (`tenant_id`,`check_id`),
                                              KEY `idx_tenant_material` (`tenant_id`,`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='材料盘点单明细';

-- ----------------------------
-- 19. 菜单配置：材料盘点
-- ----------------------------
BEGIN;

-- 创建"材料盘点"页面菜单（属于材料库管理目录）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '材料盘点', 'wms:materialCheck:list', 2, 4, id, 'material-check', 'ep:checked', 'wms/materialCheck/index', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0
FROM `system_menu` WHERE `name` = '材料库管理' AND `deleted` = 0 LIMIT 1;

SET @materialCheckMenuId = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('材料盘点查询', 'wms:materialCheck:query', 3, 1, @materialCheckMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料盘点新增', 'wms:materialCheck:create', 3, 2, @materialCheckMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料盘点修改', 'wms:materialCheck:update', 3, 3, @materialCheckMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料盘点删除', 'wms:materialCheck:delete', 3, 4, @materialCheckMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料盘点导出', 'wms:materialCheck:export', 3, 5, @materialCheckMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料盘点确认', 'wms:materialCheck:confirm', 3, 6, @materialCheckMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0),
('材料盘点作废', 'wms:materialCheck:cancel', 3, 7, @materialCheckMenuId, '', '', '', NULL, 0, 1, 1, 1, 'admin', NOW(), 'admin', NOW(), 0);

-- 将权限分配给超级管理员角色
SELECT @super_admin_role_id := id FROM `system_role` WHERE `code` = 'super_admin' AND `deleted` = 0 LIMIT 1;
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @super_admin_role_id, id, 'admin', NOW(), 'admin', NOW(), 0, 1 FROM `system_menu` WHERE `permission` LIKE 'wms:materialCheck:%'
  OR id = @materialCheckMenuId;

COMMIT;
CREATE TABLE `zn_wms_project_out` (
                                      `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                      `out_no` varchar(50) NOT NULL COMMENT '出库单号',
                                      `out_date` datetime NOT NULL COMMENT '出库日期',
                                      `project_id` bigint NOT NULL COMMENT '项目ID',
                                      `biz_status` tinyint NOT NULL DEFAULT '0' COMMENT '业务状态(0-草稿,1-待审核,2-已审核,3-已驳回)',
                                      `reviewer_id` bigint DEFAULT NULL COMMENT '审核人ID',
                                      `reviewer_name` varchar(50) DEFAULT NULL COMMENT '审核人姓名',
                                      `review_time` datetime DEFAULT NULL COMMENT '审核时间',
                                      `review_comment` varchar(500) DEFAULT NULL COMMENT '审核意见',
                                      `tenant_id` bigint NOT NULL COMMENT '租户ID',
                                      `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
                                      `remark` varchar(500) DEFAULT NULL COMMENT '备注',
                                      `creator` varchar(64) DEFAULT '' COMMENT '创建人',
                                      `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                      `updater` varchar(64) DEFAULT '' COMMENT '更新人',
                                      `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                      `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
                                      PRIMARY KEY (`id`),
                                      UNIQUE KEY `uk_tenant_out_no` (`tenant_id`,`out_no`),
                                      KEY `idx_tenant_status` (`tenant_id`,`biz_status`,`out_date`),
                                      KEY `idx_tenant_project` (`tenant_id`,`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='项目出库单主表';
CREATE TABLE `zn_wms_project_out_item` (
                                           `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                           `out_id` bigint NOT NULL COMMENT '出库单ID',
                                           `item_type` varchar(20) NOT NULL COMMENT '物资类型(product/material)',
                                           `item_id` bigint NOT NULL COMMENT '物资ID',
                                           `out_qty` decimal(18,3) NOT NULL COMMENT '出库数量',
                                           `remark` varchar(500) DEFAULT NULL COMMENT '备注',
                                           `tenant_id` bigint NOT NULL COMMENT '租户ID',
                                           `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0-禁用,1-启用)',
                                           `creator` varchar(64) DEFAULT '' COMMENT '创建人',
                                           `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                           `updater` varchar(64) DEFAULT '' COMMENT '更新人',
                                           `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                           `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0-否,1-是)',
                                           PRIMARY KEY (`id`),
                                           KEY `idx_tenant_out` (`tenant_id`,`out_id`),
                                           KEY `idx_tenant_item` (`tenant_id`,`item_type`,`item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='项目出库单明细';
ALTER TABLE `zn_wms_unit`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_project`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_product`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_product_stock`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_product_material`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_product_in`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号';

ALTER TABLE `zn_wms_product_in_item`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号';

ALTER TABLE `zn_wms_product_check`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_product_check_item`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_material`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_material_stock`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_material_in`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_material_in_item`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_stock_record`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_material_out`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_material_out_item`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_material_check`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_material_check_item`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_project_out`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';

ALTER TABLE `zn_wms_project_out_item`
    MODIFY COLUMN `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户ID';
