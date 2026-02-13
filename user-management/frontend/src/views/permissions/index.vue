<template>
  <div class="permissions-container">
    <a-card title="权限管理" :bordered="false">
      <template #extra>
        <a-button type="primary" @click="handleAdd">
          <template #icon><PlusOutlined /></template>
          新增权限
        </a-button>
      </template>

      <a-table
        :columns="columns"
        :data-source="dataSource"
        :loading="loading"
        :pagination="false"
        row-key="id"
        :default-expand-all-rows="true"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'name'">
            <span v-if="record.type === 'menu'">
              <MenuOutlined style="margin-right: 8px" />
            </span>
            <span v-else-if="record.type === 'button'">
              <ControlOutlined style="margin-right: 8px" />
            </span>
            <span v-else>
              <ApiOutlined style="margin-right: 8px" />
            </span>
            <a-tag :color="getTypeColor(record.type)" style="margin-left: 8px">
              {{ getTypeText(record.type) }}
            </a-tag>
            {{ record.name }}
          </template>
          <template v-else-if="column.key === 'icon'">
            <component :is="record.icon" v-if="record.icon" />
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="record.status === 'active' ? 'green' : 'red'">
              {{ record.status === 'active' ? '启用' : '禁用' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-button type="link" size="small" @click="handleAddChild(record)">
                新增子权限
              </a-button>
              <a-popconfirm
                title="确定要删除该权限吗？"
                ok-text="确定"
                cancel-text="取消"
                @confirm="handleDelete(record.id)"
              >
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="modalVisible"
      :title="modalTitle"
      @ok="handleModalOk"
      :confirm-loading="modalLoading"
      width="600px"
    >
      <a-form ref="formRef" :model="formState" :rules="rules" :label-col="{ span: 6 }">
        <a-form-item label="上级权限" name="parentId">
          <a-tree-select
            v-model:value="formState.parentId"
            :tree-data="parentTreeData"
            placeholder="请选择上级权限（不选则为顶级权限）"
            allow-clear
            :field-names="{ label: 'name', value: 'id', children: 'children' }"
          />
        </a-form-item>
        <a-form-item label="权限名称" name="name">
          <a-input v-model:value="formState.name" placeholder="请输入权限名称" />
        </a-form-item>
        <a-form-item label="权限编码" name="code">
          <a-input v-model:value="formState.code" placeholder="请输入权限编码，如：user:view" />
        </a-form-item>
        <a-form-item label="权限类型" name="type">
          <a-select v-model:value="formState.type" placeholder="请选择权限类型">
            <a-select-option value="menu">菜单</a-select-option>
            <a-select-option value="button">按钮</a-select-option>
            <a-select-option value="api">API</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="路由路径" name="path" v-if="formState.type === 'menu'">
          <a-input v-model:value="formState.path" placeholder="请输入路由路径，如：/users" />
        </a-form-item>
        <a-form-item label="组件路径" name="component" v-if="formState.type === 'menu'">
          <a-input
            v-model:value="formState.component"
            placeholder="请输入组件路径，如：@/views/users/index.vue"
          />
        </a-form-item>
        <a-form-item label="图标" name="icon" v-if="formState.type === 'menu'">
          <a-input v-model:value="formState.icon" placeholder="请输入图标名称" />
        </a-form-item>
        <a-form-item label="排序" name="sort">
          <a-input-number v-model:value="formState.sort" :min="0" style="width: 100%" />
        </a-form-item>
        <a-form-item label="状态" name="status">
          <a-select v-model:value="formState.status" placeholder="请选择状态">
            <a-select-option value="active">启用</a-select-option>
            <a-select-option value="inactive">禁用</a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { message } from 'ant-design-vue'
import type { FormInstance } from 'ant-design-vue'
import type { Permission, PermissionFormData } from '@/types'
import { getPermissionTree, createPermission, updatePermission, deletePermission } from '@/api'
import { MenuOutlined, ControlOutlined, ApiOutlined } from '@ant-design/icons-vue'

const loading = ref(false)
const dataSource = ref<Permission[]>([])
const parentTreeData = ref<any[]>([])

const columns = [
  { title: '权限名称', key: 'name', width: 300 },
  { title: '权限编码', dataIndex: 'code', key: 'code', width: 200 },
  { title: '路由路径', dataIndex: 'path', key: 'path', width: 200 },
  { title: '组件', dataIndex: 'component', key: 'component', width: 250 },
  { title: '排序', dataIndex: 'sort', key: 'sort', width: 80, align: 'center' },
  { title: '状态', key: 'status', width: 100, align: 'center' },
  { title: '操作', key: 'action', fixed: 'right', width: 200, align: 'center' }
]

// 新增/编辑弹窗
const modalVisible = ref(false)
const modalTitle = ref('新增权限')
const modalLoading = ref(false)
const editingId = ref<string>('')
const formRef = ref<FormInstance>()
const formState = reactive<PermissionFormData>({
  name: '',
  code: '',
  type: 'menu',
  path: '',
  icon: '',
  component: '',
  sort: 0,
  parentId: undefined,
  status: 'active'
})

const rules = {
  name: [{ required: true, message: '请输入权限名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入权限编码', trigger: 'blur' }],
  type: [{ required: true, message: '请选择权限类型', trigger: 'change' }]
}

// 获取权限树
const fetchPermissions = async () => {
  loading.value = true
  try {
    // 模拟数据
    const mockData: Permission[] = [
      {
        id: '1',
        name: '用户管理',
        code: 'user',
        type: 'menu',
        path: '/users',
        icon: 'UserOutlined',
        component: '@/views/users/index.vue',
        sort: 1,
        status: 'active',
        children: [
          {
            id: '1-1',
            name: '查看用户',
            code: 'user:view',
            type: 'button',
            sort: 1,
            status: 'active'
          },
          {
            id: '1-2',
            name: '新增用户',
            code: 'user:add',
            type: 'button',
            sort: 2,
            status: 'active'
          }
        ]
      },
      {
        id: '2',
        name: '角色管理',
        code: 'role',
        type: 'menu',
        path: '/roles',
        icon: 'TeamOutlined',
        component: '@/views/roles/index.vue',
        sort: 2,
        status: 'active',
        children: []
      },
      {
        id: '3',
        name: '权限管理',
        code: 'permission',
        type: 'menu',
        path: '/permissions',
        icon: 'SafetyOutlined',
        component: '@/views/permissions/index.vue',
        sort: 3,
        status: 'active',
        children: []
      }
    ]
    dataSource.value = mockData
    parentTreeData.value = buildParentTree(mockData)

    // const res = await getPermissionTree()
    // dataSource.value = res
    // parentTreeData.value = buildParentTree(res)
  } catch (error) {
    console.error('Fetch permissions failed:', error)
  } finally {
    loading.value = false
  }
}

// 构建父级权限树（用于选择）
const buildParentTree = (permissions: Permission[]): any[] => {
  return permissions.map((p) => ({
    id: p.id,
    name: p.name,
    code: p.code,
    children: p.children && p.children.length > 0 ? buildParentTree(p.children) : undefined
  }))
}

// 新增
const handleAdd = () => {
  modalTitle.value = '新增权限'
  editingId.value = ''
  Object.assign(formState, {
    name: '',
    code: '',
    type: 'menu',
    path: '',
    icon: '',
    component: '',
    sort: 0,
    parentId: undefined,
    status: 'active'
  })
  modalVisible.value = true
}

// 新增子权限
const handleAddChild = (record: Permission) => {
  modalTitle.value = '新增子权限'
  editingId.value = ''
  Object.assign(formState, {
    name: '',
    code: '',
    type: 'button',
    path: '',
    icon: '',
    component: '',
    sort: 0,
    parentId: record.id,
    status: 'active'
  })
  modalVisible.value = true
}

// 编辑
const handleEdit = (record: Permission) => {
  modalTitle.value = '编辑权限'
  editingId.value = record.id
  Object.assign(formState, {
    name: record.name,
    code: record.code,
    type: record.type,
    path: record.path,
    icon: record.icon,
    component: record.component,
    sort: record.sort,
    parentId: record.parentId,
    status: record.status
  })
  modalVisible.value = true
}

// 弹窗确认
const handleModalOk = async () => {
  try {
    await formRef.value?.validate()
    modalLoading.value = true

    if (editingId.value) {
      // await updatePermission(editingId.value, formState)
      message.success('更新成功')
    } else {
      // await createPermission(formState)
      message.success('创建成功')
    }

    modalVisible.value = false
    fetchPermissions()
  } catch (error) {
    console.error('Form validation failed:', error)
  } finally {
    modalLoading.value = false
  }
}

// 删除
const handleDelete = async (id: string) => {
  try {
    // await deletePermission(id)
    message.success('删除成功')
    fetchPermissions()
  } catch (error) {
    console.error('Delete permission failed:', error)
  }
}

// 辅助函数
const getTypeColor = (type: string) => {
  const colorMap: Record<string, string> = {
    menu: 'blue',
    button: 'green',
    api: 'orange'
  }
  return colorMap[type] || 'default'
}

const getTypeText = (type: string) => {
  const textMap: Record<string, string> = {
    menu: '菜单',
    button: '按钮',
    api: 'API'
  }
  return textMap[type] || type
}

onMounted(() => {
  fetchPermissions()
})
</script>

<style scoped lang="less">
.permissions-container {
  :deep(.ant-table-tbody > tr > td) {
    vertical-align: top;
  }
}
</style>
