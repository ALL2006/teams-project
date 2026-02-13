<template>
  <div class="roles-container">
    <a-card title="角色管理" :bordered="false">
      <template #extra>
        <a-button type="primary" @click="handleAdd">
          <template #icon><PlusOutlined /></template>
          新增角色
        </a-button>
      </template>

      <!-- 搜索表单 -->
      <a-form layout="inline" class="search-form">
        <a-form-item label="关键词">
          <a-input
            v-model:value="keyword"
            placeholder="角色名称/编码"
            allow-clear
            @pressEnter="handleSearch"
          />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleSearch">
              <template #icon><SearchOutlined /></template>
              搜索
            </a-button>
            <a-button @click="handleReset">
              <template #icon><ReloadOutlined /></template>
              重置
            </a-button>
          </a-space>
        </a-form-item>
      </a-form>

      <!-- 表格 -->
      <a-table
        :columns="columns"
        :data-source="dataSource"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 'active' ? 'green' : 'red'">
              {{ record.status === 'active' ? '启用' : '禁用' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'permissions'">
            <a-tag v-for="p in record.permissions?.slice(0, 3)" :key="p.id" color="blue">
              {{ p.name }}
            </a-tag>
            <span v-if="record.permissions && record.permissions.length > 3">
              等{{ record.permissions.length }}项
            </span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-button type="link" size="small" @click="handleConfigPermission(record)">
                配置权限
              </a-button>
              <a-popconfirm
                title="确定要删除该角色吗？"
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
        <a-form-item label="角色名称" name="name">
          <a-input v-model:value="formState.name" placeholder="请输入角色名称" />
        </a-form-item>
        <a-form-item label="角色编码" name="code">
          <a-input v-model:value="formState.code" placeholder="请输入角色编码" />
        </a-form-item>
        <a-form-item label="描述" name="description">
          <a-textarea v-model:value="formState.description" placeholder="请输入描述" :rows="3" />
        </a-form-item>
        <a-form-item label="状态" name="status">
          <a-select v-model:value="formState.status" placeholder="请选择状态">
            <a-select-option value="active">启用</a-select-option>
            <a-select-option value="inactive">禁用</a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 权限配置弹窗 -->
    <a-modal
      v-model:open="permissionModalVisible"
      title="配置权限"
      @ok="handlePermissionModalOk"
      :confirm-loading="permissionModalLoading"
      width="500px"
    >
      <a-form :label-col="{ span: 6 }">
        <a-form-item label="角色名称">
          <span>{{ currentRole?.name }}</span>
        </a-form-item>
        <a-form-item label="权限">
          <a-tree
            v-model:checkedKeys="checkedPermissionKeys"
            checkable
            :tree-data="permissionTreeData"
            :field-names="{ children: 'children', title: 'name', key: 'id' }"
            :check-strictly="false"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { message } from 'ant-design-vue'
import type { FormInstance } from 'ant-design-vue'
import type { Role, RoleFormData, Permission } from '@/types'
import { getRoleList, createRole, updateRole, deleteRole, assignRolePermissions } from '@/api'
import { getPermissionTree } from '@/api'

const loading = ref(false)
const dataSource = ref<Role[]>([])
const keyword = ref('')

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total: number) => `共 ${total} 条`
})

const columns = [
  { title: '角色名称', dataIndex: 'name', key: 'name', width: 150 },
  { title: '角色编码', dataIndex: 'code', key: 'code', width: 150 },
  { title: '描述', dataIndex: 'description', key: 'description' },
  { title: '权限', key: 'permissions', width: 250 },
  { title: '状态', key: 'status', width: 100, align: 'center' },
  { title: '创建时间', dataIndex: 'createdAt', key: 'createdAt', width: 180 },
  { title: '操作', key: 'action', fixed: 'right', width: 200, align: 'center' }
]

// 新增/编辑弹窗
const modalVisible = ref(false)
const modalTitle = ref('新增角色')
const modalLoading = ref(false)
const editingId = ref<string>('')
const formRef = ref<FormInstance>()
const formState = reactive<RoleFormData>({
  name: '',
  code: '',
  description: '',
  permissionIds: [],
  status: 'active'
})

const rules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

// 权限配置弹窗
const permissionModalVisible = ref(false)
const permissionModalLoading = ref(false)
const currentRole = ref<Role>()
const checkedPermissionKeys = ref<string[]>([])
const permissionTreeData = ref<Permission[]>([])

// 获取角色列表
const fetchRoles = async () => {
  loading.value = true
  try {
    // 模拟数据
    const mockData: Role[] = [
      {
        id: '1',
        name: '超级管理员',
        code: 'admin',
        description: '拥有系统所有权限',
        permissions: [
          { id: '1', name: '用户管理', code: 'user:view', type: 'menu' } as any,
          { id: '2', name: '角色管理', code: 'role:view', type: 'menu' } as any
        ],
        status: 'active',
        createdAt: '2024-01-01 00:00:00',
        updatedAt: '2024-01-01 00:00:00'
      },
      {
        id: '2',
        name: '普通用户',
        code: 'user',
        description: '普通用户角色',
        permissions: [],
        status: 'active',
        createdAt: '2024-01-02 00:00:00',
        updatedAt: '2024-01-02 00:00:00'
      }
    ]
    dataSource.value = mockData
    pagination.total = mockData.length

    // const res = await getRoleList({ page: pagination.current, pageSize: pagination.pageSize })
    // dataSource.value = res.list
    // pagination.total = res.total
  } catch (error) {
    console.error('Fetch roles failed:', error)
  } finally {
    loading.value = false
  }
}

// 获取权限树
const fetchPermissionTree = async () => {
  try {
    // 模拟数据
    permissionTreeData.value = [
      {
        id: '1',
        name: '用户管理',
        code: 'user',
        type: 'menu',
        path: '/users',
        children: [
          { id: '1-1', name: '查看用户', code: 'user:view', type: 'button' },
          { id: '1-2', name: '新增用户', code: 'user:add', type: 'button' },
          { id: '1-3', name: '编辑用户', code: 'user:edit', type: 'button' },
          { id: '1-4', name: '删除用户', code: 'user:delete', type: 'button' }
        ]
      },
      {
        id: '2',
        name: '角色管理',
        code: 'role',
        type: 'menu',
        path: '/roles',
        children: [
          { id: '2-1', name: '查看角色', code: 'role:view', type: 'button' },
          { id: '2-2', name: '新增角色', code: 'role:add', type: 'button' },
          { id: '2-3', name: '编辑角色', code: 'role:edit', type: 'button' },
          { id: '2-4', name: '删除角色', code: 'role:delete', type: 'button' }
        ]
      },
      {
        id: '3',
        name: '权限管理',
        code: 'permission',
        type: 'menu',
        path: '/permissions',
        children: [
          { id: '3-1', name: '查看权限', code: 'permission:view', type: 'button' },
          { id: '3-2', name: '新增权限', code: 'permission:add', type: 'button' },
          { id: '3-3', name: '编辑权限', code: 'permission:edit', type: 'button' },
          { id: '3-4', name: '删除权限', code: 'permission:delete', type: 'button' }
        ]
      }
    ] as Permission[]

    // const res = await getPermissionTree()
    // permissionTreeData.value = res
  } catch (error) {
    console.error('Fetch permission tree failed:', error)
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchRoles()
}

// 重置
const handleReset = () => {
  keyword.value = ''
  pagination.current = 1
  fetchRoles()
}

// 表格变化
const handleTableChange = (pag: any) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchRoles()
}

// 新增
const handleAdd = () => {
  modalTitle.value = '新增角色'
  editingId.value = ''
  Object.assign(formState, {
    name: '',
    code: '',
    description: '',
    permissionIds: [],
    status: 'active'
  })
  modalVisible.value = true
}

// 编辑
const handleEdit = (record: Role) => {
  modalTitle.value = '编辑角色'
  editingId.value = record.id
  Object.assign(formState, {
    name: record.name,
    code: record.code,
    description: record.description,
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
      // await updateRole(editingId.value, formState)
      message.success('更新成功')
    } else {
      // await createRole(formState)
      message.success('创建成功')
    }

    modalVisible.value = false
    fetchRoles()
  } catch (error) {
    console.error('Form validation failed:', error)
  } finally {
    modalLoading.value = false
  }
}

// 配置权限
const handleConfigPermission = (record: Role) => {
  currentRole.value = record
  checkedPermissionKeys.value = record.permissions?.map((p) => p.id) || []
  permissionModalVisible.value = true
}

// 权限弹窗确认
const handlePermissionModalOk = async () => {
  if (!currentRole.value) return

  permissionModalLoading.value = true
  try {
    // await assignRolePermissions(currentRole.value.id, checkedPermissionKeys.value)
    message.success('权限配置成功')
    permissionModalVisible.value = false
    fetchRoles()
  } catch (error) {
    console.error('Assign permissions failed:', error)
  } finally {
    permissionModalLoading.value = false
  }
}

// 删除
const handleDelete = async (id: string) => {
  try {
    // await deleteRole(id)
    message.success('删除成功')
    fetchRoles()
  } catch (error) {
    console.error('Delete role failed:', error)
  }
}

onMounted(() => {
  fetchRoles()
  fetchPermissionTree()
})
</script>

<style scoped lang="less">
.roles-container {
  .search-form {
    margin-bottom: 16px;
  }
}
</style>
