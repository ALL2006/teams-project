import { request } from '@/utils/request'
import type {
  AuditLog,
  AuditLogQueryParams,
  AuditLogListResponse
} from '@/types'

// 获取审计日志列表
export const getAuditLogList = (params: AuditLogQueryParams) => {
  return request.get<AuditLogListResponse>('/audit-logs', { params })
}

// 获取审计日志详情
export const getAuditLogDetail = (id: string) => {
  return request.get<AuditLog>(`/audit-logs/${id}`)
}

// 导出审计日志
export const exportAuditLogs = (params: AuditLogQueryParams) => {
  return request.get('/audit-logs/export', {
    params,
    responseType: 'blob'
  })
}

// 获取操作类型列表
export const getActionTypes = () => {
  return request.get<string[]>('/audit-logs/action-types')
}

// 获取模块列表
export const getModuleTypes = () => {
  return request.get<string[]>('/audit-logs/module-types')
}
