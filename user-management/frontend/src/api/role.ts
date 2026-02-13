import { request } from '@/utils/request'
import type {
  Role,
  RoleFormData,
  RoleQueryParams,
  RoleListResponse,
  ApiResponse
} from '@/types'

// 获取角色列表
export const getRoleList = (params: RoleQueryParams) => {
  return request.get<RoleListResponse>('/roles', { params })
}

// 获取角色详情
export const getRoleDetail = (id: string) => {
  return request.get<Role>(`/roles/${id}`)
}

// 创建角色
export const createRole = (data: RoleFormData) => {
  return request.post<Role>('/roles', data)
}

// 更新角色
export const updateRole = (id: string, data: Partial<RoleFormData>) => {
  return request.put<Role>(`/roles/${id}`, data)
}

// 删除角色
export const deleteRole = (id: string) => {
  return request.delete<ApiResponse>(`/roles/${id}`)
}

// 修改角色状态
export const updateRoleStatus = (id: string, status: string) => {
  return request.patch<Role>(`/roles/${id}/status`, { status })
}

// 获取所有角色（不分页）
export const getAllRoles = () => {
  return request.get<Role[]>('/roles/all')
}

// 为角色分配权限
export const assignRolePermissions = (roleId: string, permissionIds: string[]) => {
  return request.post<Role>(`/roles/${roleId}/permissions`, { permissionIds })
}

// 获取角色的权限
export const getRolePermissions = (roleId: string) => {
  return request.get<string[]>(`/roles/${roleId}/permissions`)
}

// 为用户分配角色
export const assignUserRoles = (userId: string, roleIds: string[]) => {
  return request.post<User>(`/users/${userId}/roles`, { roleIds })
}
