# 项目开发规范（强制）

## 目录

- [1. 传输类型约定](#1-传输类型约定)
- [2. 展示与格式化](#2-展示与格式化)
- [3. 后端落库与 VO](#3-后端落库与-vo)
- [4. 小程序端（UniApp）接口返回结构](#4-小程序端uniapp接口返回结构强制)
  - [4.1 request 统一返回约定](#41-request-统一返回约定)
  - [4.2 列表不显示的常见原因与处理方式](#42-列表不显示的常见原因与处理方式)
- [5. 小程序端（UniApp）日期字段保存](#5-小程序端uniapp日期字段保存强制)
  - [5.1 传输类型](#51-传输类型)
  - [5.2 常见错误与处理方式](#52-常见错误与处理方式)
- [6. 语言规范](#6-语言规范强制)
- [7. 管理端列表页 UI 规范](#7-管理端列表页-ui-规范强制)
  - [7.1 页面结构](#71-页面结构强制)
  - [7.2 el-table 必填属性](#72-el-table-必填属性强制)
  - [7.3 el-table-column 规范](#73-el-table-column-规范)
  - [7.4 按钮样式规范](#74-按钮样式规范)
  - [7.5 搜索表单规范](#75-搜索表单规范)
  - [7.6 新建列表页流程](#76-新建列表页流程强制)
  - [7.7 常见错误清单](#77-常见错误清单)

---

## 1. 传输类型约定

- 管理端（Vue3）与后端（Spring Boot）接口交互，涉及时间字段统一使用“时间戳（毫秒，Number）”传输
- 前端时间控件 `el-date-picker` 统一使用 `value-format="x"`（毫秒时间戳）
- 列表查询的时间范围同样使用时间戳数组（`[start, end]`，毫秒）

## 2. 展示与格式化

- 页面展示统一使用项目现有的时间格式化工具（如 `dateFormatter`）
- 导出 Excel 以接口返回的字段为准，确保与页面展示一致

## 3. 后端落库与 VO

- 后端 VO 时间字段使用 `LocalDateTime`（或项目约定类型），由框架统一处理“时间戳 ↔ 时间类型”的转换
- 新增/更新接口的 VO 字段命名与数据库字段保持一致（如 `startTime/endTime`）

## 4. 小程序端（UniApp）接口返回结构（强制）

### 4.1 request 统一返回约定

- 小程序端 `utils/request.js` 会 `resolve(res.data)`，即接口返回对象形如：`{ code, data, msg }`
- 业务分页数据通常在 `data` 下：`data.list`、`data.total`

### 4.2 列表不显示的常见原因与处理方式

- 常见错误：页面中直接使用 `res.list` / `res.total`，导致永远取不到数据
- 正确做法（推荐）：统一做一层兼容解析，避免后端返回字段轻微差异造成空列表

```js
const resp = await apiCall(params)
const data = resp.data || resp || {}
const list = data.list || data.rows || []
const total = data.total || 0
```

## 5. 小程序端（UniApp）日期字段保存（强制）

### 5.1 传输类型

- 小程序端与后端交互的时间字段同样遵循“时间戳（毫秒，Number）”传输

### 5.2 常见错误与处理方式

- 常见错误：`picker mode="date"` 返回 `YYYY-MM-DD` 字符串，直接提交给后端，后端 VO 为 `LocalDateTime` 时可能解析失败，最终保存为 `null`
- 正确做法：提交前将 `YYYY-MM-DD` 转为毫秒时间戳

```js
if (submitData.startTime) {
  submitData.startTime = new Date(submitData.startTime + ' 00:00:00').getTime()
} else {
  submitData.startTime = null
}

if (submitData.endTime) {
  submitData.endTime = new Date(submitData.endTime + ' 23:59:59').getTime()
} else {
  submitData.endTime = null
}
```

## 6. 语言规范（强制）

- 与用户的所有对话必须使用**简体中文**
- 代码注释也必须使用简体中文
- 生成的**实施计划书（Implementation Plan）**要求必须使用**简体中文**
- 保持语言一致性，不要混用中英文

## 7. 管理端列表页 UI 规范（强制）

参考文件：[yudao-ui-admin-vue3/src/views/wms/project/index.vue](file:///d:/projects/2026/yudao-all/ruoyi-vue-pro-boot/branches/minprogram-huading/yudao-ui/yudao-ui-admin-vue3/src/views/wms/project/index.vue)、[yudao-ui-admin-vue3/src/views/wms/product/index.vue](file:///d:/projects/2026/yudao-all/ruoyi-vue-pro-boot/branches/minprogram-huading/yudao-ui/yudao-ui-admin-vue3/src/views/wms/product/index.vue)

### 7.1 页面结构（强制）

搜索区和列表区必须各自用独立的 `ContentWrap` 包裹，形成明确的上下分区：

```vue
<template>
  <ContentWrap>
    <el-form :inline="true" :model="queryParams" class="-mb-15px" label-width="xxpx">
      <el-form-item label="字段1" prop="field1">...</el-form-item>
      <el-form-item label="字段2" prop="field2">...</el-form-item>
      <!-- 操作按钮放在最后一个 el-form-item 内 -->
      <el-form-item>
        <el-button @click="handleQuery">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="primary" plain @click="xxx">操作1</el-button>
        <el-button type="success" plain @click="xxx">操作2</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" :show-overflow-tooltip="true" :stripe="true">
      <el-table-column type="selection" width="55" />
      <el-table-column align="center" label="字段A" prop="fieldA" min-width="xxx" />
      <el-table-column align="center" label="字段B" min-width="xxx">
        <template #default="{ row }">
          <!-- 内容 -->
        </template>
      </el-table-column>
      <el-table-column align="center" label="操作" fixed="right" min-width="xxx">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleXxx(row)">操作</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:page="queryParams.pageNo" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
  </ContentWrap>
</template>
```

### 7.2 el-table 必填属性（强制）

```vue
<el-table
  v-loading="loading"
  :data="list"
  :show-overflow-tooltip="true"  <!-- 必须：文字溢出时显示 tooltip -->
  :stripe="true"                  <!-- 必须：斑马纹，提升可读性 -->
  @selection-change="handleSelectionChange"
>
```

### 7.3 el-table-column 规范

| 规范项 | 错误写法 | 正确写法 | 说明 |
|--------|---------|---------|------|
| 宽度设置 | `width="120"` | `min-width="120"` | `width` 固定值在大屏下过窄，`min-width` 自适应更好 |
| 状态标签 | `<el-tag :type="row.status === 1 ? 'success' : 'danger'">` | `<el-tag v-if="row.status === 1" type="success">启用</el-tag><el-tag v-else type="danger">禁用</el-tag>` | `v-if/v-else` 结构更清晰，避免三元嵌套 |
| 模板插槽 | `#default="scope"` | `#default="{ row }"` | 解构写法更简洁，与 Vue 3 风格一致 |
| 溢出提示 | 在 `el-table-column` 上单独设置 `:show-overflow-tooltip` | 不设置，依赖表格级别统一控制 | 避免属性覆盖冲突 |
| 选择列 | 有多选需求时添加 | `<el-table-column type="selection" width="55" />` | 宽度固定 55px |

### 7.4 按钮样式规范

| 按钮类型 | 必须属性 | 说明 |
|---------|---------|------|
| 搜索/重置 | 无特殊属性 | 默认样式 |
| 所有操作按钮（新增/导出/删除等） | `type="xxx" plain` | 必须带 `plain`，实心按钮在列表页过于浓重 |
| 危险操作 | `type="danger" plain` | 删除、批量禁用等 |
| 主要操作 | `type="primary" plain` | 新增、编辑等 |
| 成功操作 | `type="success" plain` | 导出、启用等 |
| 警告操作 | `type="warning" plain` | 批量结束等 |

### 7.5 搜索表单规范

- `label-width` 根据标签文字长度设置（常见值：68px、80px、90px）
- 输入控件统一使用 `class="!w-240px"` 固定宽度
- 所有搜索字段和操作按钮放在同一个 `<el-form>` 中
- 搜索按钮和重置按钮放在最后一个 `<el-form-item>` 内
- 搜索字段和操作按钮不分开为多个 form

### 7.6 新建列表页流程（强制）

1. 先完整读取参考文件 `wms/project/index.vue` 或 `wms/product/index.vue`
2. 复制其完整结构作为模板
3. 只修改以下部分：
   - API 接口名称和导入
   - `queryParams` 中的搜索字段
   - `el-table-column` 中的 `prop`、`label`
   - 操作列的按钮和事件
   - `getList`、`handleQuery`、`handleReset` 等业务逻辑
4. 不要凭记忆重建页面结构，确保每个属性与参考文件一致

### 7.7 常见错误清单

| # | 错误 | 正确 |
|---|------|------|
| 1 | 搜索区和列表区放在同一个 `ContentWrap` | 各自独立 `ContentWrap` |
| 2 | 表格缺少 `stripe` 属性 | 必须添加 `:stripe="true"` |
| 3 | 表格缺少 `show-overflow-tooltip` | 必须添加 `:show-overflow-tooltip="true"` |
| 4 | 列宽度用 `width` 而非 `min-width` | 使用 `min-width` |
| 5 | 状态列用三元表达式 | 改用 `v-if/v-else` |
| 6 | 操作按钮缺少 `plain` | 所有操作按钮加 `plain` |
| 7 | 表格列单独设置 `show-overflow-tooltip` | 依赖表格级别统一控制 |
| 8 | 缺少 `remark`（备注）列 | 按需添加，数据展示更完整 |
