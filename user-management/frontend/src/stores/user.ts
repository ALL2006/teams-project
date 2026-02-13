import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo } from '@/types'
import { login as loginApi, logout as logoutApi, getCurrentUser } from '@/api'
import { message } from 'ant-design-vue'
import router from '@/router'

export const useUserStore = defineStore(
  'user',
  () => {
    const token = ref<string>('')
    const userInfo = ref<UserInfo | null>(null)
    const permissions = ref<string[]>([])
    const roles = ref<string[]>([])

    const isLogin = computed(() => !!token.value)
    const hasPermission = computed(() => (permission: string) => {
      return permissions.value.includes(permission) || permissions.value.includes('*')
    })
    const hasRole = computed(() => (role: string) => {
      return roles.value.includes(role)
    })

    // 登录
    const login = async (username: string, password: string) => {
      try {
        const res = await loginApi({ username, password })
        token.value = res.token
        userInfo.value = res.user
        roles.value = res.user.roles
        permissions.value = res.user.permissions
        message.success('登录成功')
        return true
      } catch (error) {
        console.error('Login failed:', error)
        return false
      }
    }

    // 登出
    const logout = async () => {
      try {
        await logoutApi()
      } catch (error) {
        console.error('Logout failed:', error)
      } finally {
        token.value = ''
        userInfo.value = null
        permissions.value = []
        roles.value = []
        router.push('/login')
      }
    }

    // 获取用户信息
    const getUserInfo = async () => {
      try {
        const res = await getCurrentUser()
        userInfo.value = res
        roles.value = res.roles
        permissions.value = res.permissions
        return res
      } catch (error) {
        console.error('Get user info failed:', error)
        throw error
      }
    }

    // 设置Token
    const setToken = (newToken: string) => {
      token.value = newToken
    }

    return {
      token,
      userInfo,
      permissions,
      roles,
      isLogin,
      hasPermission,
      hasRole,
      login,
      logout,
      getUserInfo,
      setToken
    }
  },
  {
    persist: {
      key: 'user-store',
      storage: localStorage,
      paths: ['token', 'userInfo', 'permissions', 'roles']
    }
  }
)
