import { request } from '@/utils/request'
import type {
  User,
  UserFormData,
  UserQueryParams,
  UserListResponse,
  ApiResponse
} from '@/types'

// 获取用户列表
export const getUserList = (params: UserQueryParams) => {
  return request.get<UserListResponse>('/users', { params })
}

// 获取用户详情
export const getUserDetail = (id: string) => {
  return request.get<User>(`/users/${id}`)
}

// 创建用户
export const createUser = (data: UserFormData) => {
  return request.post<User>('/users', data)
}

// 更新用户
export const updateUser = (id: string, data: Partial<UserFormData>) => {
  return request.put<User>(`/users/${id}`, data)
}

// 删除用户
export const deleteUser = (id: string) => {
  return request.delete<ApiResponse>(`/users/${id}`)
}

// 批量删除用户
export const batchDeleteUsers = (ids: string[]) => {
  return request.delete<ApiResponse>('/users/batch', { data: { ids } })
}

// 修改用户状态
export const updateUserStatus = (id: string, status: string) => {
  return request.patch<User>(`/users/${id}/status`, { status })
}

// 重置用户密码
export const resetUserPassword = (id: string, newPassword: string) => {
  return request.post<ApiResponse>(`/users/${id}/reset-password`, { newPassword })
}

// 批量导入用户
export const importUsers = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<ApiResponse>('/users/import', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 导出用户模板
export const exportUserTemplate = () => {
  return request.get('/users/export-template', {
    responseType: 'blob'
  })
}

// 导出用户数据
export const exportUsers = (params: UserQueryParams) => {
  return request.get('/users/export', {
    params,
    responseType: 'blob'
  })
}

// 获取所有用户（不分页，用于下拉选择）
export const getAllUsers = () => {
  return request.get<User[]>('/users/all')
}
