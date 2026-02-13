<template>
  <div class="audit-logs-container">
    <a-card title="审计日志" :bordered="false">
      <template #extra>
        <a-button @click="handleExport">
          <template #icon><DownloadOutlined /></template>
          导出
        </a-button>
      </template>

      <!-- 搜索表单 -->
      <a-form layout="inline" class="search-form" :model="queryForm">
        <a-form-item label="用户名">
          <a-input
            v-model:value="queryForm.userId"
            placeholder="请输入用户名"
            allow-clear
            @pressEnter="handleSearch"
          />
        </a-form-item>
        <a-form-item label="操作类型">
          <a-select
            v-model:value="queryForm.action"
            placeholder="请选择操作类型"
            allow-clear
            style="width: 150px"
          >
            <a-select-option value="login">登录</a-select-option>
            <a-select-option value="logout">登出</a-select-option>
            <a-select-option value="create">创建</a-select-option>
            <a-select-option value="update">更新</a-select-option>
            <a-select-option value="delete">删除</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="模块">
          <a-select
            v-model:value="queryForm.module"
            placeholder="请选择模块"
            allow-clear
            style="width: 120px"
          >
            <a-select-option value="user">用户</a-select-option>
            <a-select-option value="role">角色</a-select-option>
            <a-select-option value="permission">权限</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="结果">
          <a-select
            v-model:value="queryForm.result"
            placeholder="请选择结果"
            allow-clear
            style="width: 100px"
          >
            <a-select-option value="success">成功</a-select-option>
            <a-select-option value="failure">失败</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="时间范围">
          <a-range-picker
            v-model:value="dateRange"
            :placeholder="['开始时间', '结束时间']"
            format="YYYY-MM-DD HH:mm:ss"
            show-time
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
        :scroll="{ x: 1500 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'result'">
            <a-tag :color="record.result === 'success' ? 'green' : 'red'">
              {{ record.result === 'success' ? '成功' : '失败' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-button type="link" size="small" @click="handleViewDetail(record)">
              查看详情
            </a-button>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 详情弹窗 -->
    <a-modal v-model:open="detailModalVisible" title="日志详情" :footer="null" width="700px">
      <a-descriptions bordered :column="2" v-if="currentLog">
        <a-descriptions-item label="操作用户">{{ currentLog.username }}</a-descriptions-item>
        <a-descriptions-item label="操作时间">{{ currentLog.createdAt }}</a-descriptions-item>
        <a-descriptions-item label="操作类型">{{ currentLog.action }}</a-descriptions-item>
        <a-descriptions-item label="模块">{{ currentLog.module }}</a-descriptions-item>
        <a-descriptions-item label="请求方法">
          <a-tag>{{ currentLog.method }}</a-tag>
        </a-descriptions-item>
        <a-descriptions-item label="操作结果">
          <a-tag :color="currentLog.result === 'success' ? 'green' : 'red'">
            {{ currentLog.result === 'success' ? '成功' : '失败' }}
          </a-tag>
        </a-descriptions-item>
        <a-descriptions-item label="请求URL" :span="2">{{ currentLog.url }}</a-descriptions-item>
        <a-descriptions-item label="IP地址">{{ currentLog.ip }}</a-descriptions-item>
        <a-descriptions-item label="User Agent" :span="1">
          <a-tooltip :title="currentLog.userAgent">
            <span class="user-agent">{{ currentLog.userAgent }}</span>
          </a-tooltip>
        </a-descriptions-item>
        <a-descriptions-item label="请求参数" :span="2" v-if="currentLog.params">
          <pre class="params-preview">{{ JSON.stringify(currentLog.params, null, 2) }}</pre>
        </a-descriptions-item>
        <a-descriptions-item label="错误信息" :span="2" v-if="currentLog.errorMessage">
          <span class="error-message">{{ currentLog.errorMessage }}</span>
        </a-descriptions-item>
      </a-descriptions>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import type { AuditLog, AuditLogQueryParams } from '@/types'
import { getAuditLogList } from '@/api'
import dayjs from 'dayjs'

const loading = ref(false)
const dataSource = ref<AuditLog[]>([])
const dateRange = ref<any[]>([])

const queryForm = reactive<AuditLogQueryParams>({
  page: 1,
  pageSize: 10,
  userId: '',
  action: undefined,
  module: undefined,
  result: undefined,
  startTime: undefined,
  endTime: undefined
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total: number) => `共 ${total} 条`
})

const columns = [
  { title: '用户名', dataIndex: 'username', key: 'username', width: 120 },
  { title: '操作', dataIndex: 'action', key: 'action', width: 100 },
  { title: '模块', dataIndex: 'module', key: 'module', width: 100 },
  { title: '请求方法', dataIndex: 'method', key: 'method', width: 100 },
  { title: 'IP地址', dataIndex: 'ip', key: 'ip', width: 130 },
  { title: '结果', key: 'result', width: 80, align: 'center' },
  { title: '操作时间', dataIndex: 'createdAt', key: 'createdAt', width: 180 },
  { title: '操作', key: 'action', fixed: 'right', width: 100, align: 'center' }
]

// 详情弹窗
const detailModalVisible = ref(false)
const currentLog = ref<AuditLog>()

// 获取审计日志列表
const fetchLogs = async () => {
  loading.value = true
  try {
    // 模拟数据
    const mockData: AuditLog[] = [
      {
        id: '1',
        userId: '1',
        username: 'admin',
        action: 'login',
        module: 'auth',
        method: 'POST',
        url: '/api/auth/login',
        ip: '192.168.1.1',
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        result: 'success',
        createdAt: '2024-01-15 10:30:00'
      },
      {
        id: '2',
        userId: '1',
        username: 'admin',
        action: 'create',
        module: 'user',
        method: 'POST',
        url: '/api/users',
        ip: '192.168.1.1',
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        params: { username: 'test', email: 'test@example.com' },
        result: 'success',
        createdAt: '2024-01-15 10:35:00'
      },
      {
        id: '3',
        userId: '2',
        username: 'user001',
        action: 'delete',
        module: 'user',
        method: 'DELETE',
        url: '/api/users/123',
        ip: '192.168.1.2',
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        result: 'failure',
        errorMessage: '没有权限删除该用户',
        createdAt: '2024-01-15 11:00:00'
      }
    ]
    dataSource.value = mockData
    pagination.total = mockData.length

    // const res = await getAuditLogList(queryForm)
    // dataSource.value = res.list
    // pagination.total = res.total
  } catch (error) {
    console.error('Fetch audit logs failed:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  if (dateRange.value && dateRange.value.length === 2) {
    queryForm.startTime = dayjs(dateRange.value[0]).format('YYYY-MM-DD HH:mm:ss')
    queryForm.endTime = dayjs(dateRange.value[1]).format('YYYY-MM-DD HH:mm:ss')
  } else {
    queryForm.startTime = undefined
    queryForm.endTime = undefined
  }

  queryForm.page = 1
  pagination.current = 1
  fetchLogs()
}

// 重置
const handleReset = () => {
  dateRange.value = []
  Object.assign(queryForm, {
    page: 1,
    pageSize: 10,
    userId: '',
    action: undefined,
    module: undefined,
    result: undefined,
    startTime: undefined,
    endTime: undefined
  })
  pagination.current = 1
  fetchLogs()
}

// 表格变化
const handleTableChange = (pag: any) => {
  queryForm.page = pag.current
  queryForm.pageSize = pag.pageSize
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchLogs()
}

// 查看详情
const handleViewDetail = (record: AuditLog) => {
  currentLog.value = record
  detailModalVisible.value = true
}

// 导出
const handleExport = () => {
  message.info('导出功能开发中')
}

onMounted(() => {
  fetchLogs()
})
</script>

<style scoped lang="less">
.audit-logs-container {
  .search-form {
    margin-bottom: 16px;
  }

  .user-agent {
    display: inline-block;
    max-width: 300px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .params-preview {
    max-height: 200px;
    overflow: auto;
    background: #f5f5f5;
    padding: 8px;
    border-radius: 4px;
    font-size: 12px;
  }

  .error-message {
    color: #ff4d4f;
  }
}
</style>
