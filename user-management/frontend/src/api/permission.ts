import { request } from '@/utils/request'
import type {
  Permission,
  PermissionFormData,
  PermissionTreeResponse,
  ApiResponse
} from '@/types'

// 获取权限树
export const getPermissionTree = () => {
  return request.get<Permission[]>('/permissions/tree')
}

// 获取权限列表（平铺）
export const getPermissionList = () => {
  return request.get<Permission[]>('/permissions')
}

// 获取权限详情
export const getPermissionDetail = (id: string) => {
  return request.get<Permission>(`/permissions/${id}`)
}

// 创建权限
export const createPermission = (data: PermissionFormData) => {
  return request.post<Permission>('/permissions', data)
}

// 更新权限
export const updatePermission = (id: string, data: Partial<PermissionFormData>) => {
  return request.put<Permission>(`/permissions/${id}`, data)
}

// 删除权限
export const deletePermission = (id: string) => {
  return request.delete<ApiResponse>(`/permissions/${id}`)
}

// 修改权限状态
export const updatePermissionStatus = (id: string, status: string) => {
  return request.patch<Permission>(`/permissions/${id}/status`, { status })
}

// 移动权限（修改父级）
export const movePermission = (id: string, parentId: string | null) => {
  return request.patch<Permission>(`/permissions/${id}/move`, { parentId })
}
