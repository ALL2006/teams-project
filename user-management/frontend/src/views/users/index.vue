<template>
  <div class="users-container">
    <a-card title="用户管理" :bordered="false">
      <template #extra>
        <a-space>
          <a-button @click="handleExport">
            <template #icon><DownloadOutlined /></template>
            导出
          </a-button>
          <a-button @click="handleImport">
            <template #icon><UploadOutlined /></template>
            导入
          </a-button>
          <a-button type="primary" @click="handleAdd">
            <template #icon><PlusOutlined /></template>
            新增用户
          </a-button>
        </a-space>
      </template>

      <!-- 搜索表单 -->
      <a-form layout="inline" class="search-form" :model="queryForm">
        <a-form-item label="关键词">
          <a-input
            v-model:value="queryForm.keyword"
            placeholder="用户名/邮箱/手机号"
            allow-clear
            @pressEnter="handleSearch"
          />
        </a-form-item>
        <a-form-item label="状态">
          <a-select
            v-model:value="queryForm.status"
            placeholder="请选择状态"
            allow-clear
            style="width: 120px"
          >
            <a-select-option value="active">正常</a-select-option>
            <a-select-option value="inactive">禁用</a-select-option>
            <a-select-option value="locked">锁定</a-select-option>
          </a-select>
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
        :row-selection="rowSelection"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'avatar'">
            <a-avatar :src="record.avatar" :size="32">
              {{ record.realName?.charAt(0) || record.username.charAt(0) }}
            </a-avatar>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">
              {{ getStatusText(record.status) }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'roles'">
            <a-tag v-for="role in record.roles" :key="role.id" color="blue">
              {{ role.name }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-button type="link" size="small" @click="handleResetPassword(record)">
                重置密码
              </a-button>
              <a-popconfirm
                title="确定要删除该用户吗？"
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
        <a-form-item label="用户名" name="username">
          <a-input v-model:value="formState.username" placeholder="请输入用户名" />
        </a-form-item>
        <a-form-item label="邮箱" name="email">
          <a-input v-model:value="formState.email" placeholder="请输入邮箱" />
        </a-form-item>
        <a-form-item label="手机号" name="phone">
          <a-input v-model:value="formState.phone" placeholder="请输入手机号" />
        </a-form-item>
        <a-form-item label="真实姓名" name="realName">
          <a-input v-model:value="formState.realName" placeholder="请输入真实姓名" />
        </a-form-item>
        <a-form-item label="密码" name="password" v-if="!editingId">
          <a-input-password v-model:value="formState.password" placeholder="请输入密码" />
        </a-form-item>
        <a-form-item label="状态" name="status">
          <a-select v-model:value="formState.status" placeholder="请选择状态">
            <a-select-option value="active">正常</a-select-option>
            <a-select-option value="inactive">禁用</a-select-option>
            <a-select-option value="locked">锁定</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="角色" name="roleIds">
          <a-select
            v-model:value="formState.roleIds"
            mode="multiple"
            placeholder="请选择角色"
            :options="roleOptions"
            :field-names="{ label: 'name', value: 'id' }"
          />
        </a-form-item>
        <a-form-item label="部门" name="department">
          <a-input v-model:value="formState.department" placeholder="请输入部门" />
        </a-form-item>
        <a-form-item label="职位" name="position">
          <a-input v-model:value="formState.position" placeholder="请输入职位" />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 导入弹窗 -->
    <a-modal v-model:open="importModalVisible" title="批量导入用户" @ok="handleImportOk">
      <a-upload-dragger
        v-model:fileList="importFileList"
        :before-upload="beforeUpload"
        :remove="handleRemove"
        accept=".xlsx,.xls"
      >
        <p class="ant-upload-drag-icon">
          <InboxOutlined />
        </p>
        <p class="ant-upload-text">点击或拖拽文件到此区域上传</p>
        <p class="ant-upload-hint">支持上传 .xlsx 或 .xls 格式的Excel文件</p>
      </a-upload-dragger>
      <template #footer>
        <a-space>
          <a-button @click="downloadTemplate">下载模板</a-button>
          <a-button @click="importModalVisible = false">取消</a-button>
          <a-button type="primary" @click="handleImportOk" :loading="importLoading">
            开始导入
          </a-button>
        </a-space>
      </template>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { message, Modal } from 'ant-design-vue'
import type { FormInstance } from 'ant-design-vue'
import type { User, UserFormData, UserQueryParams } from '@/types'
import { getUserList, createUser, updateUser, deleteUser, resetUserPassword } from '@/api'
import { getAllRoles } from '@/api'
import { readExcel } from '@/utils'

const loading = ref(false)
const dataSource = ref<User[]>([])
const queryForm = reactive<UserQueryParams>({
  page: 1,
  pageSize: 10,
  keyword: '',
  status: undefined
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total: number) => `共 ${total} 条`
})

const columns = [
  { title: '头像', key: 'avatar', width: 80, align: 'center' },
  { title: '用户名', dataIndex: 'username', key: 'username', width: 120 },
  { title: '真实姓名', dataIndex: 'realName', key: 'realName', width: 120 },
  { title: '邮箱', dataIndex: 'email', key: 'email', width: 180 },
  { title: '手机号', dataIndex: 'phone', key: 'phone', width: 130 },
  { title: '角色', key: 'roles', width: 150 },
  { title: '部门', dataIndex: 'department', key: 'department', width: 120 },
  { title: '职位', dataIndex: 'position', key: 'position', width: 120 },
  { title: '状态', key: 'status', width: 100, align: 'center' },
  { title: '创建时间', dataIndex: 'createdAt', key: 'createdAt', width: 180 },
  { title: '操作', key: 'action', fixed: 'right', width: 200, align: 'center' }
]

// 表格选择
const selectedRowKeys = ref<string[]>([])
const rowSelection = computed(() => ({
  selectedRowKeys: selectedRowKeys.value,
  onChange: (keys: string[]) => {
    selectedRowKeys.value = keys
  }
}))

// 新增/编辑弹窗
const modalVisible = ref(false)
const modalTitle = ref('新增用户')
const modalLoading = ref(false)
const editingId = ref<string>('')
const formRef = ref<FormInstance>()
const formState = reactive<UserFormData>({
  username: '',
  email: '',
  phone: '',
  realName: '',
  password: '',
  status: 'active',
  roleIds: [],
  department: '',
  position: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

// 角色选项
const roleOptions = ref<any[]>([])

// 导入弹窗
const importModalVisible = ref(false)
const importLoading = ref(false)
const importFileList = ref<any[]>([])

// 获取用户列表
const fetchUsers = async () => {
  loading.value = true
  try {
    // 模拟数据
    const mockData: User[] = [
      {
        id: '1',
        username: 'admin',
        email: 'admin@example.com',
        phone: '13800138000',
        realName: '管理员',
        avatar: '',
        status: 'active',
        roles: [{ id: '1', name: '超级管理员', code: 'admin' } as any],
        department: '技术部',
        position: '技术总监',
        createdAt: '2024-01-01 00:00:00',
        updatedAt: '2024-01-01 00:00:00'
      },
      {
        id: '2',
        username: 'user001',
        email: 'user001@example.com',
        phone: '13800138001',
        realName: '张三',
        avatar: '',
        status: 'active',
        roles: [{ id: '2', name: '普通用户', code: 'user' } as any],
        department: '产品部',
        position: '产品经理',
        createdAt: '2024-01-02 00:00:00',
        updatedAt: '2024-01-02 00:00:00'
      }
    ]
    dataSource.value = mockData
    pagination.total = mockData.length

    // const res = await getUserList(queryForm)
    // dataSource.value = res.list
    // pagination.total = res.total
  } catch (error) {
    console.error('Fetch users failed:', error)
  } finally {
    loading.value = false
  }
}

// 获取角色列表
const fetchRoles = async () => {
  try {
    // 模拟数据
    roleOptions.value = [
      { id: '1', name: '超级管理员', code: 'admin' },
      { id: '2', name: '普通用户', code: 'user' },
      { id: '3', name: '访客', code: 'guest' }
    ]
    // const res = await getAllRoles()
    // roleOptions.value = res
  } catch (error) {
    console.error('Fetch roles failed:', error)
  }
}

// 搜索
const handleSearch = () => {
  queryForm.page = 1
  pagination.current = 1
  fetchUsers()
}

// 重置
const handleReset = () => {
  Object.assign(queryForm, {
    page: 1,
    pageSize: 10,
    keyword: '',
    status: undefined
  })
  pagination.current = 1
  fetchUsers()
}

// 表格变化
const handleTableChange = (pag: any) => {
  queryForm.page = pag.current
  queryForm.pageSize = pag.pageSize
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchUsers()
}

// 新增
const handleAdd = () => {
  modalTitle.value = '新增用户'
  editingId.value = ''
  Object.assign(formState, {
    username: '',
    email: '',
    phone: '',
    realName: '',
    password: '',
    status: 'active',
    roleIds: [],
    department: '',
    position: ''
  })
  modalVisible.value = true
}

// 编辑
const handleEdit = (record: User) => {
  modalTitle.value = '编辑用户'
  editingId.value = record.id
  Object.assign(formState, {
    username: record.username,
    email: record.email,
    phone: record.phone,
    realName: record.realName,
    status: record.status,
    roleIds: record.roles.map((r) => r.id),
    department: record.department,
    position: record.position
  })
  modalVisible.value = true
}

// 弹窗确认
const handleModalOk = async () => {
  try {
    await formRef.value?.validate()
    modalLoading.value = true

    if (editingId.value) {
      // await updateUser(editingId.value, formState)
      message.success('更新成功')
    } else {
      // await createUser(formState)
      message.success('创建成功')
    }

    modalVisible.value = false
    fetchUsers()
  } catch (error) {
    console.error('Form validation failed:', error)
  } finally {
    modalLoading.value = false
  }
}

// 删除
const handleDelete = async (id: string) => {
  try {
    // await deleteUser(id)
    message.success('删除成功')
    fetchUsers()
  } catch (error) {
    console.error('Delete user failed:', error)
  }
}

// 重置密码
const handleResetPassword = (record: User) => {
  Modal.confirm({
    title: '重置密码',
    content: `确定要重置用户 ${record.username} 的密码吗？`,
    onOk: async () => {
      try {
        // await resetUserPassword(record.id, '123456')
        message.success('密码重置成功，新密码为：123456')
      } catch (error) {
        console.error('Reset password failed:', error)
      }
    }
  })
}

// 导出
const handleExport = () => {
  message.info('导出功能开发中')
}

// 导入
const handleImport = () => {
  importFileList.value = []
  importModalVisible.value = true
}

const beforeUpload = (file: File) => {
  importFileList.value = [file]
  return false
}

const handleRemove = () => {
  importFileList.value = []
}

const downloadTemplate = () => {
  message.info('下载模板功能开发中')
}

const handleImportOk = async () => {
  if (importFileList.value.length === 0) {
    message.warning('请选择要上传的文件')
    return
  }

  const file = importFileList.value[0].originFileObj
  if (!file) {
    message.warning('文件上传失败')
    return
  }

  importLoading.value = true
  try {
    const data = await readExcel(file)
    console.log('Excel data:', data)
    // await importUsers(file)
    message.success(`导入成功，共导入 ${data.length} 条数据`)
    importModalVisible.value = false
    fetchUsers()
  } catch (error) {
    console.error('Import failed:', error)
    message.error('导入失败')
  } finally {
    importLoading.value = false
  }
}

// 辅助函数
const getStatusColor = (status: string) => {
  const colorMap: Record<string, string> = {
    active: 'green',
    inactive: 'red',
    locked: 'orange'
  }
  return colorMap[status] || 'default'
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    active: '正常',
    inactive: '禁用',
    locked: '锁定'
  }
  return textMap[status] || status
}

onMounted(() => {
  fetchUsers()
  fetchRoles()
})
</script>

<style scoped lang="less">
.users-container {
  .search-form {
    margin-bottom: 16px;
  }
}
</style>
