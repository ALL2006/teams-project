<template>
  <div class="dashboard-container">
    <a-row :gutter="[16, 16]">
      <a-col :xs="24" :sm="12" :lg="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="总用户数"
            :value="statistics.totalUsers"
            :prefix="h(UserOutlined)"
            :value-style="{ color: '#1890ff' }"
          />
        </a-card>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="总角色数"
            :value="statistics.totalRoles"
            :prefix="h(TeamOutlined)"
            :value-style="{ color: '#52c41a' }"
          />
        </a-card>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="总权限数"
            :value="statistics.totalPermissions"
            :prefix="h(SafetyOutlined)"
            :value-style="{ color: '#faad14' }"
          />
        </a-card>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <a-card :bordered="false" class="stat-card">
          <a-statistic
            title="今日登录"
            :value="statistics.todayLogins"
            :prefix="h(LoginOutlined)"
            :value-style="{ color: '#722ed1' }"
          />
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="[16, 16]" style="margin-top: 16px">
      <a-col :xs="24" :lg="12">
        <a-card title="最近操作日志" :bordered="false">
          <a-list :data-source="recentLogs" size="small">
            <template #renderItem="{ item }">
              <a-list-item>
                <a-list-item-meta>
                  <template #title>
                    {{ item.username }} - {{ item.action }}
                  </template>
                  <template #description>
                    {{ item.module }} | {{ item.createdAt }}
                  </template>
                </a-list-item-meta>
                <template #actions>
                  <a-tag :color="item.result === 'success' ? 'green' : 'red'">
                    {{ item.result === 'success' ? '成功' : '失败' }}
                  </a-tag>
                </template>
              </a-list-item>
            </template>
          </a-list>
        </a-card>
      </a-col>
      <a-col :xs="24" :lg="12">
        <a-card title="系统信息" :bordered="false">
          <a-descriptions :column="1" bordered>
            <a-descriptions-item label="系统名称">用户管理系统</a-descriptions-item>
            <a-descriptions-item label="系统版本">v1.0.0</a-descriptions-item>
            <a-descriptions-item label="运行环境">
              {{ ua.os.name }} {{ ua.os.version }}
            </a-descriptions-item>
            <a-descriptions-item label="浏览器">
              {{ ua.browser.name }} {{ ua.browser.version }}
            </a-descriptions-item>
            <a-descriptions-item label="服务器时间">{{ serverTime }}</a-descriptions-item>
          </a-descriptions>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, h } from 'vue'
import { UserOutlined, TeamOutlined, SafetyOutlined, LoginOutlined } from '@ant-design/icons-vue'

const statistics = ref({
  totalUsers: 0,
  totalRoles: 0,
  totalPermissions: 0,
  todayLogins: 0
})

const recentLogs = ref<any[]>([])
const serverTime = ref('')
let timer: any = null

const ua = ref({
  os: { name: 'Windows', version: '11' },
  browser: { name: 'Chrome', version: '120.0' }
})

// 获取统计数据
const fetchStatistics = async () => {
  try {
    // 模拟数据
    statistics.value = {
      totalUsers: 1234,
      totalRoles: 8,
      totalPermissions: 56,
      todayLogins: 23
    }
  } catch (error) {
    console.error('Fetch statistics failed:', error)
  }
}

// 获取最近日志
const fetchRecentLogs = async () => {
  try {
    // 模拟数据
    recentLogs.value = [
      { username: 'admin', action: '登录', module: '认证', result: 'success', createdAt: '2024-01-15 10:30:00' },
      { username: 'admin', action: '创建用户', module: '用户管理', result: 'success', createdAt: '2024-01-15 10:35:00' },
      { username: 'user001', action: '删除角色', module: '角色管理', result: 'failure', createdAt: '2024-01-15 11:00:00' },
      { username: 'admin', action: '修改权限', module: '权限管理', result: 'success', createdAt: '2024-01-15 11:15:00' },
      { username: 'user002', action: '登录', module: '认证', result: 'success', createdAt: '2024-01-15 11:30:00' }
    ]
  } catch (error) {
    console.error('Fetch recent logs failed:', error)
  }
}

// 更新服务器时间
const updateServerTime = () => {
  const now = new Date()
  serverTime.value = now.toLocaleString('zh-CN')
}

onMounted(() => {
  fetchStatistics()
  fetchRecentLogs()
  updateServerTime()
  timer = setInterval(updateServerTime, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped lang="less">
.dashboard-container {
  .stat-card {
    :deep(.ant-statistic-title) {
      font-size: 14px;
      color: rgba(0, 0, 0, 0.65);
    }

    :deep(.ant-statistic-content) {
      font-size: 24px;
    }
  }
}
</style>
