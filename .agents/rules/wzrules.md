---
trigger: always_on
---

# 物资管理（华鼎）研发规则（强制）

## 1. 必须遵守的来源文档（保持与代码一致）

开发过程中必须以以下文件为准，并保证其内容始终与项目代码、数据库保持一致（任何变更不得只改代码不改文档）：

- `项目文档/3详细设计.md`
- `项目文档/6数据库设计.md`
- `项目文档/SQL脚本/最新脚本.sql`

## 2. 变更记录要求（同步写入）

涉及数据库结构、字段、索引、约束、初始化数据、脚本调整，或与之相关的设计变更时，必须在同一次修改中同步更新以下文件，确保"最新脚本"与"变更记录"可追溯：

- `项目文档/7数据库变更.md`：记录变更内容、影响范围、兼容性说明、回滚方式（如适用）
- `项目文档/4设计修改.md`：记录设计调整原因与对应功能影响
- `项目文档/SQL脚本/最新脚本.sql`：维护可直接落库的最新版本脚本（与代码/数据库一致）

## 3. SQL 同步要求（强制）

### 3.1 必须同步的场景

涉及以下数据库变更时，**必须**将对应的 SQL 语句同步到 `项目文档/SQL脚本/最新脚本.sql`：

| 变更类型 | 示例 | 同步内容 |
|---------|------|---------|
| 新增表 | `CREATE TABLE zn_wms_xxx` | 完整的 CREATE TABLE 语句 |
| 新增字段 | `ALTER TABLE xxx ADD COLUMN xxx` | ALTER TABLE ADD COLUMN 语句 |
| 新增索引 | `ALTER TABLE xxx ADD INDEX/KEY` | ALTER TABLE ADD INDEX 语句 |
| 修改字段 | `ALTER TABLE xxx MODIFY/COLUMN` | ALTER TABLE MODIFY 语句 |
| 删除字段 | `ALTER TABLE xxx DROP COLUMN` | ALTER TABLE DROP COLUMN 语句 |
| 新增菜单/权限 | `INSERT INTO system_menu` | 完整的 INSERT 语句 |
| 新增数据 | `INSERT INTO xxx` | 完整的 INSERT 语句 |

### 3.2 同步规范

1. **ALTER TABLE 语句格式**：
   ```sql
   -- ----------------------------
   -- X. 表名称变更：zn_xxx
   -- ----------------------------
   ALTER TABLE `zn_xxx` ADD COLUMN `new_field` bigint DEFAULT NULL COMMENT '新字段' AFTER `existing_field`;
   ```

2. **INSERT INTO system_menu 语句格式**：
   ```sql
   -- ----------------------------
   -- 菜单：物资管理 -> xxx -> yyy
   -- ----------------------------
   INSERT INTO `system_menu` (...)
   VALUES (...);
   ```

3. **新增表语句格式**：
   ```sql
   -- ----------------------------
   -- X. 表名称 xxx
   -- ----------------------------
   CREATE TABLE IF NOT EXISTS `zn_xxx` (
     `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
     ...
   ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='表注释';
   ```

### 3.3 同步时机

- **开发阶段**：在编写完数据库变更后，立即同步到 `最新脚本.sql`
- **禁止延迟**：不允许先提交代码后补充 SQL 脚本
- **一致性检查**：每次代码提交前，确认 SQL 脚本与实际数据库结构一致
