---
name: "ui-ux-pro-max"
description: "提供全栈 UI/UX 指导和前端代码优化。Invoke when user asks for UI/UX design advice, frontend optimization, or full-stack design guidance."
---

# UI/UX Pro Max

全栈 UI/UX 指导技能，提供专业的界面设计建议、前端代码优化和用户体验提升方案。

## 核心功能

### 1. UI/UX 设计建议

**适用场景**：
- 设计新页面或组件时需要布局建议
- 优化现有界面的用户体验
- 颜色、字体、间距等视觉设计问题
- 响应式设计和移动端适配

**设计原则**：
- 遵循项目现有的 UI 框架风格（Element Plus / Ant Design Vue）
- 保持界面一致性和可访问性
- 优先考虑用户操作流程的便捷性
- 遵循移动端优先的设计理念

**响应式规范**：
- 桌面端：完整功能展示，充分利用屏幕空间
- 平板端：自适应布局，保持核心功能可用
- 移动端：简化操作，优先展示关键信息

### 2. 前端代码优化

**代码质量维度**：
- **性能优化**：减少重渲染、优化大数据渲染、懒加载策略
- **可维护性**：组件拆分、代码复用、类型安全
- **用户体验**：加载状态、空状态、错误处理、交互反馈
- **代码风格**：遵循项目现有规范和最佳实践

**常见优化场景**：

#### 2.1 列表渲染优化
```vue
<!-- 使用虚拟滚动处理大数据量 -->
<el-table-v2
  v-if="list.length > 100"
  :data="list"
  :columns="columns"
  :row-height="50"
/>

<!-- 使用 computed 缓存处理逻辑 -->
const visibleList = computed(() => {
  return list.value.filter(item => filterCondition.value(item))
})
```

#### 2.2 表单验证优化
```vue
<!-- 使用 async-validator 进行复杂验证 -->
<el-form
  ref="formRef"
  :model="formData"
  :rules="rules"
>
  <el-form-item label="用户名" prop="username">
    <el-input v-model="formData.username" />
  </el-form-item>
</el-form>

<!-- 验证规则示例 -->
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' },
    { validator: validateUsername, trigger: 'blur' }
  ]
}
```

#### 2.3 交互反馈优化
```vue
<!-- 加载状态 -->
<el-skeleton :loading="loading" animated>
  <template #template>
    <el-skeleton-item variant="h3" style="width: 50%" />
    <el-skeleton-item variant="text" style="margin-right: 16px" />
  </template>
  <template #default>
    <ContentDisplay :data="data" />
  </template>
</el-skeleton>

<!-- 空状态 -->
<el-empty
  v-if="!list.length && !loading"
  description="暂无数据"
>
  <el-button type="primary" @click="handleCreate">
    创建第一个项目
  </el-button>
</el-empty>

<!-- 错误状态 -->
<el-result
  v-if="error"
  icon="error"
  title="加载失败"
  :sub-title="error.message"
>
  <template #extra>
    <el-button type="primary" @click="retry">重试</el-button>
  </template>
</el-result>
```

### 3. 全栈 UI/UX 指导

**前后端协作规范**：
- API 设计考虑前端使用场景
- 数据结构设计便于前端展示
- 错误信息设计便于用户理解
- 状态码设计便于错误处理

**状态管理建议**：
```typescript
// 使用 Pinia 进行状态管理
import { defineStore } from 'pinia'

interface ProjectState {
  list: Project[]
  loading: boolean
  error: Error | null
  pagination: {
    pageNo: number
    pageSize: number
    total: number
  }
}

export const useProjectStore = defineStore('project', {
  state: (): ProjectState => ({
    list: [],
    loading: false,
    error: null,
    pagination: {
      pageNo: 1,
      pageSize: 10,
      total: 0
    }
  }),

  actions: {
    async fetchList() {
      this.loading = true
      this.error = null
      try {
        const res = await projectApi.getProjectPage({
          pageNo: this.pagination.pageNo,
          pageSize: this.pagination.pageSize
        })
        this.list = res.list
        this.pagination.total = res.total
      } catch (error) {
        this.error = error
      } finally {
        this.loading = false
      }
    }
  }
})
```

**权限与用户体验平衡**：
- 后端必须校验权限，前端提供友好的无权限提示
- 敏感操作需要二次确认
- 批量操作需要进度反馈
- 撤销/重做支持（如适用）

## 使用场景示例

### 场景 1：优化列表页加载性能
**问题**：数据量大的列表页加载缓慢，滚动卡顿

**优化建议**：
1. 实现分页/虚拟滚动
2. 使用 `v-memo` 缓存不变的行
3. 延迟加载非关键列
4. 开启表格虚拟滚动（el-table-v2）

### 场景 2：改善表单用户体验
**问题**：复杂表单填写效率低，错误提示不明确

**优化建议**：
1. 分步骤表单引导
2. 实时字段级验证
3. 自动保存草稿
4. 智能默认值和建议

### 场景 3：统一多端设计风格
**问题**：管理端和小程序端界面风格不一致

**优化建议**：
1. 建立统一的设计令牌（颜色、字体、间距）
2. 抽取公共组件
3. 保持交互模式一致
4. 响应式布局适配

## 注意事项

- 设计建议需考虑项目现有技术栈和框架
- 代码优化需遵循项目现有规范
- 优先解决影响核心功能的体验问题
- 保持设计方案与产品需求一致
- 考虑性能与体验的平衡
