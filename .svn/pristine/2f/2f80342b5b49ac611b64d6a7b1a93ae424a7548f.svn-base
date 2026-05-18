

-- =========================
-- 产品盘点菜单和权限配置
-- =========================

BEGIN;

-- 获取产品库管理父菜单ID（如果不存在则获取物资管理顶级菜单）
SELECT @product_library_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `name` = '产品库管理' AND `type` = 1 AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    (SELECT id FROM `system_menu` WHERE `name` = '物资管理' AND `parent_id` = 0 AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1)
);

-- 1. 创建"产品盘点"菜单（在产品库管理下，和产品列表同级）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
SELECT '产品盘点', 'wms:productCheck:list', 2, 2, @product_library_menu_id, 'productCheck', 'ep:document-checked', 'wms/productCheck/index', 'WmsProductCheck', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0' 
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productCheck:list' AND `deleted` = b'0')
AND @product_library_menu_id IS NOT NULL;

-- 获取产品盘点菜单ID
SELECT @product_check_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `permission` = 'wms:productCheck:list' AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 2. 添加产品盘点按钮权限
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

COMMIT;

-- 3. 为超级管理员角色分配产品盘点权限
BEGIN;
SELECT @admin_role_id := id FROM `system_role` WHERE `code` = 'super_admin' AND `deleted` = b'0' LIMIT 1;

INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @admin_role_id, `id`, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM `system_menu` 
WHERE `deleted` = b'0'
AND `permission` LIKE 'wms:productCheck:%';

COMMIT;
-- =========================



-- =========================
-- 产品盘点菜单和权限配置
-- =========================

BEGIN;

-- 获取物资管理顶级菜单ID
SELECT @wms_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `name` = '物资管理' AND `parent_id` = 0 AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 1. 创建"产品盘点"菜单（与产品库管理，出库申请管理同级别）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
SELECT '产品盘点', 'wms:productCheck:list', 2, 5, @wms_menu_id, 'productCheck', 'ep:document-checked', 'wms/productCheck/index', 'WmsProductCheck', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0' 
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productCheck:list' AND `deleted` = b'0')
AND @wms_menu_id > 0;

-- 获取产品盘点菜单ID
SELECT @product_check_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `permission` = 'wms:productCheck:list' AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 2. 添加产品盘点按钮权限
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

COMMIT;

-- 3. 为超级管理员角色分配产品盘点权限
BEGIN;
SELECT @admin_role_id := id FROM `system_role` WHERE `code` = 'super_admin' AND `deleted` = b'0' LIMIT 1;

INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @admin_role_id, `id`, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM `system_menu` 
WHERE `deleted` = b'0'
AND `permission` LIKE 'wms:productCheck:%';

COMMIT;


BEGIN;

-- 获取物资管理顶级菜单ID
SELECT @wms_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `name` = '物资管理' AND `parent_id` = 0 AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 1. 创建"产品盘点"菜单（与产品库管理，出库申请管理同级别）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '产品盘点', 'wms:productCheck:list', 2, 5, @wms_menu_id, 'productCheck', 'ep:document-checked', 'wms/productCheck/index', 'WmsProductCheck', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
    WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:productCheck:list' AND `deleted` = b'0')
AND @wms_menu_id > 0;

-- 获取产品盘点菜单ID
SELECT @product_check_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `permission` = 'wms:productCheck:list' AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 2. 添加产品盘点按钮权限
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

COMMIT;

-- 3. 为超级管理员角色分配产品盘点权限
BEGIN;
SELECT @admin_role_id := id FROM `system_role` WHERE `code` = 'super_admin' AND `deleted` = b'0' LIMIT 1;

INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @admin_role_id, `id`, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM `system_menu`
WHERE `deleted` = b'0'
  AND `permission` LIKE 'wms:productCheck:%';

COMMIT;


-- =========================
-- 工具管理菜单和权限配置
-- =========================
BEGIN;

-- 获取物资管理顶级菜单ID
SELECT @wms_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `name` = '物资管理' AND `parent_id` = 0 AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 1. 创建“工具管理”目录（沿用现有目录名，避免重复）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具管理', '', 1, 6, @wms_menu_id, 'tool-manage', 'ep:tools', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `name` = '工具管理' AND `type` = 1 AND `deleted` = b'0')
  AND @wms_menu_id > 0;

SELECT @tool_manage_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `name` = '工具管理' AND `type` = 1 AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 2. 创建“工具列表”页面菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具列表', 'wms:tool:list', 2, 1, @tool_manage_menu_id, 'tool', 'ep:tool', 'wms/tools/index', 'WmsTool', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:tool:list' AND `deleted` = b'0')
  AND @tool_manage_menu_id > 0;

SELECT @tool_list_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `permission` = 'wms:tool:list' AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 3. 创建“工具借还列表”页面菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具借还列表', 'wms:toolLoan:list', 2, 2, @tool_manage_menu_id, 'toolLoan', 'ep:switch', 'wms/toolborrow/index', 'WmsToolLoan', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:toolLoan:list' AND `deleted` = b'0')
  AND @tool_manage_menu_id > 0;

SELECT @tool_loan_list_menu_id := COALESCE(
    (SELECT id FROM `system_menu` WHERE `permission` = 'wms:toolLoan:list' AND `deleted` = b'0' ORDER BY `id` DESC LIMIT 1),
    0
);

-- 4. 工具列表按钮权限
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具查询', 'wms:tool:query', 3, 1, @tool_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:tool:query' AND `deleted` = b'0')
  AND @tool_list_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具新增', 'wms:tool:create', 3, 2, @tool_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:tool:create' AND `deleted` = b'0')
  AND @tool_list_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具修改', 'wms:tool:update', 3, 3, @tool_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:tool:update' AND `deleted` = b'0')
  AND @tool_list_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具删除', 'wms:tool:delete', 3, 4, @tool_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:tool:delete' AND `deleted` = b'0')
  AND @tool_list_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具导出', 'wms:tool:export', 3, 5, @tool_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:tool:export' AND `deleted` = b'0')
  AND @tool_list_menu_id > 0;

-- 5. 工具借还列表按钮权限
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具借还查询', 'wms:toolLoan:query', 3, 1, @tool_loan_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:toolLoan:query' AND `deleted` = b'0')
  AND @tool_loan_list_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具借还新增', 'wms:toolLoan:create', 3, 2, @tool_loan_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:toolLoan:create' AND `deleted` = b'0')
  AND @tool_loan_list_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具借还修改', 'wms:toolLoan:update', 3, 3, @tool_loan_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:toolLoan:update' AND `deleted` = b'0')
  AND @tool_loan_list_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具借还删除', 'wms:toolLoan:delete', 3, 4, @tool_loan_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:toolLoan:delete' AND `deleted` = b'0')
  AND @tool_loan_list_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具借还导出', 'wms:toolLoan:export', 3, 5, @tool_loan_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:toolLoan:export' AND `deleted` = b'0')
  AND @tool_loan_list_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具借出确认', 'wms:toolLoan:confirm', 3, 6, @tool_loan_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:toolLoan:confirm' AND `deleted` = b'0')
  AND @tool_loan_list_menu_id > 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '工具归还登记', 'wms:toolLoan:return', 3, 7, @tool_loan_list_menu_id, '', '#', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'wms:toolLoan:return' AND `deleted` = b'0')
  AND @tool_loan_list_menu_id > 0;

COMMIT;

-- 6. 为超级管理员角色分配工具管理权限
BEGIN;
SELECT @admin_role_id := id FROM `system_role` WHERE `code` = 'super_admin' AND `deleted` = b'0' LIMIT 1;

INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT @admin_role_id, `id`, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM `system_menu`
WHERE `deleted` = b'0'
  AND (`permission` LIKE 'wms:tool:%' OR `permission` LIKE 'wms:toolLoan:%' OR `permission` IN ('wms:tool:list', 'wms:toolLoan:list'));

COMMIT;




