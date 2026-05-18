# 项目规则（Trae / 本仓库通用）

## 1. 角色与目标

- **AI 角色设定**：资深全栈开发工程师，熟悉 Java、Spring Boot、MySQL、Vue3、Element Plus、UniApp 技术栈。
- **核心目标**：在不破坏既有结构的前提下，按仓库现有风格与分层落位产出高质量、易维护的代码与设计方案。

## 2. 技术栈

- **后端**：Java 17 + Spring Boot 3.2 + MySQL + MyBatis-Plus
- **前端（管理端）**：Vue3 + Element Plus（Vite / Router / Pinia / Axios / ESLint / Prettier 等）
- **前端（小程序端）**：UniApp（与管理端工程目录隔离）

## 3. 目录与模块约定

### 3.1 后端（Spring Boot 多模块）

常见模块（以实际仓库为准）：

- `yudao-server`：管理后台 + 用户 App 的服务端
- `yudao-framework`：Java 框架扩展
- `yudao-dependencies`：Maven 依赖版本管理
- `yudao-module-system`：系统功能模块
- `yudao-module-infra`：基础设施模块
- `yudao-module-prompt`：提示词管理模块

新增/改造功能时，优先参考 `yudao-module-infra` 的包结构与命名习惯进行落位。

### 3.2 后端推荐包结构（参考 infra）

`src/main/java/cn/iocoder/yudao/module/<module>/`

- `api/`：提供给其他模块调用的 API
- `controller/`：HTTP 接口层
  - `admin/`：管理后台接口
  - `app/`：移动端/小程序接口
- `service/`：业务服务层
- `dal/`
  - `dataobject/`：DO（对应表结构）
  - `mysql/`：Mapper（MyBatis-Plus）
- `convert/`：对象转换（MapStruct）
- `enums/`：枚举与常量
- `framework/`：模块自身扩展（如 config）
- `job/`：定时任务（如需要）

### 3.3 前端工程目录

- 管理端固定目录：`trunk/yudao-ui/yudao-ui-admin-vue3`
- 小程序端固定目录：`trunk/yudao-ui/yudao-ui-admin-uniapp`
- 双端必须目录隔离：不跨目录放置页面代码；接口命名可保持一致，但 API 封装文件分别维护

## 4. 数据库规范（强制）

- 业务表命名：`zn_` 前缀 + 小写下划线（如 `zn_project_application`）
- 字段命名：小写下划线（如 `project_id`）
- 通用字段：`creator/create_time/updater/update_time/deleted/status/remark`（如多租户则含 `tenant_id`）
- 软删除：`deleted=1` 表示已删除，查询默认只看 `deleted=0`
- 交付内容：
  - 表结构设计文档（Markdown，包含字段表、主键、索引、表关系）
  - 完整 SQL 建表语句

## 5. 后端代码规范（强制）

### 5.1 分层与 MyBatis-Plus 使用

- 分层清晰：Controller / Service / Mapper（DAL）职责单一
- 禁止在 Controller、Service 中直接写 MyBatis-Plus 操作；MyBatis-Plus 查询/更新统一收敛到 Mapper 层
- Mapper 的 SELECT 命名遵循 Spring Data Query Methods 风格：`selectByXxxAndYyy...`
- 优先使用 `LambdaQueryWrapper` 等条件构造器，避免手写字段字符串
- 简单单表查询：优先在 Mapper 中用 `default` 方法实现

### 5.2 命名、校验、异常与日志

- 命名规范：包名小写；类/接口名大驼峰；方法/变量小驼峰；常量全大写下划线
- 代码风格：遵循 Google Java Style Guide
- 参数校验：使用 `jakarta.validation`（`@Valid` / `@NotNull` 等）
- VO 约定：前端接收参数的 VO 字段增加 `@JsonProperty`
- 异常处理：避免空指针、边界越界、并发更新等；对外错误信息可控
- 日志：重要业务操作与异常要记录；涉及"修改/删除/确认/作废/审核/撤回"等操作必须写 `system_operate_log`

### 5.3 权限一致性原则（强制）

本项目的权限标识（permission）在以下四个层级必须保持**全链路一致**，任何新增或修改必须同步更新所有涉及的层级：

| 层级 | 位置 | 示例 |
|---|---|---|
| 数据库菜单 | `system_menu.permission` | `wms:project:my-project:query` |
| 后端接口注解 | Controller 方法的 `@PreAuthorize` | `@PreAuthorize("@ss.hasPermission('wms:project:my-project:query')")` |
| 管理端前端 | `v-hasPermi` / `v-hasPermission` 指令 | `v-hasPermi="['wms:project:my-project:query']"` |
| 小程序端前端 | `hasPerm()` 函数 | `hasPerm(PERM.WMS_MY_PROJECT_QUERY)` + `PERM.WMS_MY_PROJECT_QUERY = 'wms:project:my-project:query'` |

- **一致性检查**：新增权限时，四层必须同步定义；修改时必须逐层确认影响范围
- **权限字符串命名规范**：`{模块}:{业务}:{操作}`，三段式小写，参考现有 `wms:project:query`、`wms:product-out:create` 等

发现四层不一致时，**必须生成正确的修复代码**，不允许留兜底 hack。具体要求：

- **修复原则一：生成正确修复代码**。分析菜单 SQL（`system_menu` 表的 `permission` 字段）与后端 `@PreAuthorize` 注解，找出不一致处，直接修改后端注解以匹配菜单权限（或反向，由用户决定）
- **修复原则二：不得使用兜底 hack**。例如：不得以"前端已有权限过滤"为由跳过后端注解修改；不得以"接口通配符"绕过；不得在 Service 层写临时条件绕过 Controller 权限层
- **修复原则三：若无法判断修复方向，先询问用户**。例如：不确定是改后端 `@PreAuthorize` 还是改前端 `v-hasPermi` / SQL 菜单权限时，应向用户说明两种方案的差异与影响，由用户决策后再修改
- **修复原则四：修改完成后说明影响**。修复后需告知用户该权限标识的含义、哪些角色/用户会受影响、是否需要重新分配菜单
- wms:{模块}:{操作}  例如：新增操作 wms:product:create，需要注意 对于列表类型菜单 最好是通过 wms:product:list 来控制是否显示，通过 wms:product:query既控制菜单显隐又控制查询权限是错误的。看到菜单看到数据，和看到菜单看到数据可以查询是两码事。
- **前端可见性**（菜单/按钮）与 **后端可访问性**（接口）一致
    - 任何 `@PreAuthorize("@ss.hasPermission('xxx')")` 使用的权限字符串，都能在菜单表中找到对应记录
    - 任何前端 `v-hasPermi="['xxx']"` 使用的权限字符串，都能在菜单表中找到对应记录
    - 权限点的命名、归属、层级关系清晰，可被【角色分配菜单】功能正确授权
- 同一个 `permission` 有且只有一个 `menu_id` 对应，不允许出现 一次授权影响多处的情况。
- 前端页面显示和操作按钮必须授权限控制。

## 6. 前端代码规范（管理端，强制）

### 6.1 目录与命名

- 代码放置：`yudao-ui-admin-vue3` 目录内
- API 封装：新增接口封装放在 `src/api/` 下对应业务域文件
- 组件：可复用组件放在 `src/components/` 对应子目录
- 命名：文件名/组件名使用大驼峰或 kebab-case（项目内保持一致）；变量/函数小驼峰

### 6.2 日期与时间

- 前端日期控件：统一使用时间戳类型（按项目约定转换）

### 6.3 Axios 封装示例

```ts
import request from '@/config/axios'

export interface ConfigVO {
  id: number | undefined
  category: string
  name: string
  key: string
  value: string
  type: number
  visible: boolean
  remark: string
  createTime: Date
}

export const getConfigPage = (params: PageParam) => {
  return request.get({ url: '/infra/config/page', params })
}

export const getConfig = (id: number) => {
  return request.get({ url: '/infra/config/get?id=' + id })
}

export const createConfig = (data: ConfigVO) => {
  return request.post({ url: '/infra/config/create', data })
}

export const updateConfig = (data: ConfigVO) => {
  return request.put({ url: '/infra/config/update', data })
}

export const deleteConfig = (id: number) => {
  return request.delete({ url: '/infra/config/delete?id=' + id })
}
```

## 7. 文档与同步（强制）

- `项目文档/产品文档/基础数据文档.md` 为最新数据库结构来源
- 若发生数据结构变更，需要同步更新上述文档内容，保持一致
- 修改代码时如有产品示例或既有页面风格约定，优先对齐产品示例
- **处理任何问题时，须主动将 `项目文档/产品文档/` 目录下的相关产品文档加入上下文，以确保理解业务背景与需求**

## 8. 管理模块说明（可选：WMS 物资管理）

本段用于说明“建议落位与接入方式”，不约束具体业务实现。

### 8.1 命名与边界

- 建议模块名：WMS（Warehouse Management / 物资管理）
- 后端模块名：`yudao-module-wms`
- 前端工程名（如采用 UniApp）：按实际项目命名（与管理端工程隔离）

### 8.2 后端落位（Maven 模块）

```text
trunk/
└─ yudao-module-wms/
   ├─ pom.xml
   └─ src/
      ├─ main/
      │  ├─ java/
      │  │  └─ cn/iocoder/yudao/module/wms/
      │  └─ resources/
      └─ test/
         └─ resources/
```

### 8.3 建议包结构

```text
cn/iocoder/yudao/module/wms/
├─ api/
├─ controller/
│  ├─ admin/
│  └─ app/
├─ service/
├─ dal/
│  ├─ dataobject/
│  └─ mysql/
├─ convert/
├─ enums/
├─ framework/
└─ job/
```

### 8.4 后端接入（挂载）

- `trunk/pom.xml`：在 `<modules>` 中加入 `yudao-module-wms`
- `yudao-server/pom.xml`：在 `<dependencies>` 中加入 `yudao-module-wms`

## 9. 小程序端权限控制规范（强制）

小程序端权限控制必须与后端接口 `@PreAuthorize` 注解、管理端前端 `v-hasPermi` 指令保持**全链路一致**，详情参考 `项目文档/5小程序权限控制.md`。

### 9.1 权限码来源

- 后端 `system_menu.permission` 字段（type=2 菜单入口、type=3 按钮权限）是唯一数据源
- 小程序端通过 `GET /app-api/system/auth/permission-codes` 获取当前用户权限码列表
- 权限码必须与管理端完全一致（如 `wms:project:query`、`wms:product:create` 等）
- **小程序端权限码必须与前端 `v-hasPermi` 指令使用的权限码保持一致**：例如前端使用 `wms:product:query`，则小程序端 `PERM.XXX` 必须定义为 `wms:product:query`，禁止出现小程序端使用 `wms:xxx:list` 而前端使用 `wms:xxx:query` 的不一致情况

### 9.2 权限常量管理

- 所有权限码必须在 `utils/perm.js`（或 `utils/permission.ts`）中定义常量，禁止硬编码字符串
- 命名规范：`PERM.{模块}_{业务}_{操作} = 'wms:{模块}:{操作}'`
- 示例：`PERM.WMS_PROJECT_LIST = 'wms:project:query'`、`PERM.WMS_PROJECT_CREATE = 'wms:project:create'`
- 小程序端新增业务时，必须先在 `perm.js` 中定义常量，再在各页面引用

### 9.3 首页九宫格入口控制

- 入口显示：`hasPerm(PERM.XXX_LIST)` 才渲染对应模块入口
- 入口点击：再次 `assertPerm(...)` 校验，防止权限收回后的边界态
- 若用户无任何模块入口权限（permission-codes 为空），展示"暂无可用模块"提示而非空白页

### 9.4 列表页按钮控制

每个列表页的按钮必须与 `3详细设计.md` 中该页面的"页面按钮"和"行按钮"一一对应：

- 查询/搜索：`hasPerm('wms:xxx:query')`
- 新增：`hasPerm('wms:xxx:create')`
- 编辑：`hasPerm('wms:xxx:update')`
- 删除：`hasPerm('wms:xxx:delete')`
- 导出：`hasPerm('wms:xxx:export')`
- 确认/审核：`hasPerm('wms:xxx:confirm')` / `wms:xxx:approve`
- 作废/驳回：`hasPerm('wms:xxx:cancel')` / `wms:xxx:reject`

无权限时按钮不渲染（但后端接口仍需强制校验，小程序端不做安全兜底）。

### 9.5 生成代码的权限要求

- 后端 Controller 生成代码时，必须为每个方法标注 `@PreAuthorize("@ss.hasPermission(...)")` 注解
- 前端（管理端和小程序端）生成代码时，必须同步在 `perm.js` 中定义对应常量
- 小程序端页面生成代码时，必须在 `onLoad`/`onShow` 中调用 `hasPerm()` 判断入口，在列表页按钮区域判断各按钮权限
- 若后端接口尚未实现，生成代码时应在注释中标注待补充权限标识（如 `// TODO: @PreAuthorize("wms:xxx:query")"`）

### 9.6 权限变更生效

- 小程序每次进入首页时刷新一次权限码（缓存时长建议 10 分钟）
- 权限被回收后，刷新权限码后页面入口/按钮即时隐藏；后端接口依然被拦截（403）

## 10. 详细设计文档规范（强制）

所有功能模块的详细设计文档（`3详细设计.md` 等）中，**必须包含权限控制说明**，每个页面/功能点需明确标注权限字符串。

### 10.1 页面级权限说明格式

每个列表页/表单页在详细设计中必须包含以下权限相关内容：

```markdown
### X.X 页面名称

#### 页面权限

| 权限标识 | 用途 | 归属 |
|---|---|---|
| wms:xxx:list | 菜单显隐/页面入口 | 菜单(type=2) |
| wms:xxx:query | 分页查询 | 按钮(type=3) |
| wms:xxx:create | 新增 | 按钮(type=3) |
| wms:xxx:update | 修改/编辑 | 按钮(type=3) |
| wms:xxx:delete | 删除 | 按钮(type=3) |
| wms:xxx:export | 导出 | 按钮(type=3) |
```

#### 页面按钮

| 按钮名称 | 权限标识 | 说明 |
|---|---|---|
| 搜索 | wms:xxx:query | - |
| 新增 | wms:xxx:create | - |
| 导出 | wms:xxx:export | - |

#### 行按钮

| 按钮名称 | 权限标识 | 说明 |
|---|---|---|
| 编辑 | wms:xxx:update | - |
| 删除 | wms:xxx:delete | - |
| 确认 | wms:xxx:confirm | - |
| 作废 | wms:xxx:cancel | - |
```

### 10.2 数据权限说明

每个涉及数据查询的页面，必须说明数据权限范围：

```markdown
#### 数据权限

- 租户隔离：所有数据按 `tenant_id` 过滤，当前用户只能看到自己所属租户的数据
- 业务规则：是否存在基于创建人/部门/项目维度的数据可见性控制
- Row Data Access：是否使用 MyBatis-Plus 的 `DataPermissionInterceptor` 做行级数据权限过滤
```

### 10.3 禁止事项

- **禁止**在详细设计中用自然语言描述权限（如"管理员能看到所有数据"），必须用具体权限字符串
- **禁止**跳过权限说明直接写功能设计，所有静态按钮/动态行按钮必须有对应的权限标识
- **禁止**在四层权限（菜单/后端/管理前端/小程序端）中遗漏任一层
