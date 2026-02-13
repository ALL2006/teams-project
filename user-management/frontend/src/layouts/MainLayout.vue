<template>
  <a-layout class="main-layout">
    <a-layout-sider
      v-model:collapsed="collapsed"
      :trigger="null"
      collapsible
      class="sider"
    >
      <div class="logo">
        <img src="/logo.svg" alt="logo" v-if="!collapsed" />
        <img src="/logo-mini.svg" alt="logo" v-else />
        <span v-if="!collapsed" class="logo-title">用户管理系统</span>
      </div>
      <a-menu
        v-model:selectedKeys="selectedKeys"
        v-model:openKeys="openKeys"
        mode="inline"
        theme="dark"
        :items="menuItems"
        @click="handleMenuClick"
      />
    </a-layout-sider>
    <a-layout>
      <a-layout-header class="header">
        <div class="header-left">
          <MenuUnfoldOutlined
            v-if="collapsed"
            class="trigger"
            @click="collapsed = !collapsed"
          />
          <MenuFoldOutlined v-else class="trigger" @click="collapsed = !collapsed" />
          <a-breadcrumb class="breadcrumb">
            <a-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.title }}
            </a-breadcrumb-item>
          </a-breadcrumb>
        </div>
        <div class="header-right">
          <a-space>
            <a-dropdown>
              <template #overlay>
                <a-menu @click="handleUserMenuClick">
                  <a-menu-item key="profile">
                    <UserOutlined /> 个人中心
                  </a-menu-item>
                  <a-menu-item key="changePassword">
                    <LockOutlined /> 修改密码
                  </a-menu-item>
                  <a-menu-divider />
                  <a-menu-item key="logout">
                    <LogoutOutlined /> 退出登录
                  </a-menu-item>
                </a-menu>
              </template>
              <div class="user-info">
                <a-avatar :size="32" :src="userStore.userInfo?.avatar">
                  {{ userStore.userInfo?.realName?.charAt(0) || 'U' }}
                </a-avatar>
                <span class="username">{{ userStore.userInfo?.realName || '用户' }}</span>
                <DownOutlined />
              </div>
            </a-dropdown>
          </a-space>
        </div>
      </a-layout-header>
      <a-layout-content class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </a-layout-content>
      <a-layout-footer class="footer">
        用户管理系统 © 2024 Created by Team
      </a-layout-footer>
    </a-layout>

    <!-- 修改密码弹窗 -->
    <a-modal
      v-model:open="passwordModalVisible"
      title="修改密码"
      @ok="handleChangePassword"
      :confirm-loading="passwordLoading"
    >
      <a-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules">
        <a-form-item label="原密码" name="oldPassword">
          <a-input-password v-model:value="passwordForm.oldPassword" placeholder="请输入原密码" />
        </a-form-item>
        <a-form-item label="新密码" name="newPassword">
          <a-input-password v-model:value="passwordForm.newPassword" placeholder="请输入新密码" />
        </a-form-item>
        <a-form-item label="确认密码" name="confirmPassword">
          <a-input-password
            v-model:value="passwordForm.confirmPassword"
            placeholder="请再次输入新密码"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </a-layout>
</template>

<script setup lang="ts">
import { ref, computed, watch, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import * as Icons from '@ant-design/icons-vue'
import type { MenuProps } from 'ant-design-vue'
import { Modal } from 'ant-design-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const collapsed = ref(false)
const selectedKeys = ref<string[]>([])
const openKeys = ref<string[]>([])

const passwordModalVisible = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref()
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_rule: any, value: string) => {
        if (value !== passwordForm.value.newPassword) {
          return Promise.reject('两次输入的密码不一致')
        }
        return Promise.resolve()
      },
      trigger: 'blur'
    }
  ]
}

// 面包屑
const breadcrumbs = computed(() => {
  const matched = route.matched.filter((item) => item.meta && item.meta.title)
  return matched.map((item) => ({
    path: item.path,
    title: item.meta.title
  }))
})

// 菜单项
const menuItems = computed(() => {
  const menuMap: Record<string, any> = {
    Dashboard: { icon: Icons.DashboardOutlined },
    Users: { icon: Icons.UserOutlined },
    Roles: { icon: Icons.TeamOutlined },
    Permissions: { icon: Icons.SafetyOutlined },
    AuditLogs: { icon: Icons.FileTextOutlined },
    Profile: { icon: Icons.UserOutlined }
  }

  return router
    .getRoutes()
    .filter(
      (route) =>
        route.path !== '/login' &&
        !route.path.includes(':pathMatch') &&
        route.meta &&
        route.meta.title &&
        !route.meta.hidden
    )
    .map((route) => {
      const item: any = {
        key: route.name,
        label: route.meta.title,
        icon: menuMap[route.name as string]?.icon
          ? h(menuMap[route.name as string].icon)
          : undefined
      }
      return item
    })
})

const handleMenuClick: MenuProps['onClick'] = ({ key }) => {
  router.push({ name: key as string })
}

const handleUserMenuClick: MenuProps['onClick'] = ({ key }) => {
  if (key === 'profile') {
    router.push({ name: 'Profile' })
  } else if (key === 'changePassword') {
    passwordModalVisible.value = true
  } else if (key === 'logout') {
    Modal.confirm({
      title: '确认退出',
      content: '确定要退出登录吗？',
      onOk: async () => {
        await userStore.logout()
      }
    })
  }
}

const handleChangePassword = async () => {
  try {
    await passwordFormRef.value.validate()
    passwordLoading.value = true
    // TODO: 调用修改密码接口
    setTimeout(() => {
      passwordLoading.value = false
      passwordModalVisible.value = false
      passwordForm.value = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
      Modal.success({
        title: '密码修改成功'
      })
    }, 1000)
  } catch (error) {
    console.error('Validation failed:', error)
  }
}

// 监听路由变化更新菜单选中状态
watch(
  () => route.name,
  (newName) => {
    if (newName) {
      selectedKeys.value = [newName as string]
    }
  },
  { immediate: true }
)
</script>

<style scoped lang="less">
.main-layout {
  min-height: 100vh;
}

.sider {
  position: fixed;
  height: 100vh;
  left: 0;
  z-index: 100;
  overflow: auto;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 64px;
  background: rgba(255, 255, 255, 0.1);
  margin: 16px;
  border-radius: 8px;
  color: #fff;
  font-size: 18px;
  font-weight: bold;

  img {
    width: 32px;
    height: 32px;
    margin-right: 8px;
  }

  .logo-title {
    white-space: nowrap;
  }
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  margin-left: 200px;
  transition: margin-left 0.2s;

  &.collapsed {
    margin-left: 80px;
  }
}

.header-left {
  display: flex;
  align-items: center;

  .trigger {
    font-size: 18px;
    cursor: pointer;
    transition: color 0.3s;
  }

  .trigger:hover {
    color: #1890ff;
  }

  .breadcrumb {
    margin-left: 16px;
  }
}

.header-right {
  .user-info {
    display: flex;
    align-items: center;
    cursor: pointer;
    padding: 0 12px;
    height: 64px;

    .username {
      margin: 0 8px 0 12px;
    }
  }
}

.content {
  margin: 24px;
  margin-left: 224px;
  padding: 24px;
  background: #fff;
  min-height: calc(100vh - 64px - 70px - 48px);
  border-radius: 4px;
  transition: margin-left 0.2s;
}

.footer {
  text-align: center;
  margin-left: 200px;
}

// 动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
