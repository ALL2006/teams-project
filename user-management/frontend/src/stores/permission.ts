import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { RouteItem, MenuItem } from '@/types'
import { getPermissionTree } from '@/api'

export const usePermissionStore = defineStore('permission', () => {
  const routes = ref<RouteItem[]>([])
  const menuItems = ref<MenuItem[]>([])
  const permissions = ref<string[]>([])

  // 将权限树转换为路由
  const transformPermissionsToRoutes = (permissions: any[]): RouteItem[] => {
    const routes: RouteItem[] = []

    permissions.forEach((permission) => {
      const route: RouteItem = {
        path: permission.path || `/${permission.code}`,
        name: permission.code,
        meta: {
          title: permission.name,
          icon: permission.icon,
          requiresAuth: true
        }
      }

      if (permission.children && permission.children.length > 0) {
        route.children = transformPermissionsToRoutes(permission.children)
      }

      routes.push(route)
    })

    return routes
  }

  // 将权限树转换为菜单
  const transformPermissionsToMenus = (permissions: any[]): MenuItem[] => {
    const menus: MenuItem[] = []

    permissions.forEach((permission) => {
      if (permission.type === 'menu') {
        const menu: MenuItem = {
          key: permission.id,
          label: permission.name,
          icon: permission.icon,
          path: permission.path
        }

        if (permission.children && permission.children.length > 0) {
          menu.children = transformPermissionsToMenus(permission.children)
        }

        menus.push(menu)
      }
    })

    return menus
  }

  // 加载权限
  const loadPermissions = async () => {
    try {
      const tree = await getPermissionTree()
      permissions.value = tree.map((p) => p.code)
      routes.value = transformPermissionsToRoutes(tree)
      menuItems.value = transformPermissionsToMenus(tree)
      return true
    } catch (error) {
      console.error('Load permissions failed:', error)
      return false
    }
  }

  return {
    routes,
    menuItems,
    permissions,
    loadPermissions
  }
})
