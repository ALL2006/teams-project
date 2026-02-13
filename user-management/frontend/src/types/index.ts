// 用户相关类型
export interface User {
  id: string
  username: string
  email: string
  phone?: string
  realName?: string
  avatar?: string
  status: UserStatus
  roles: Role[]
  department?: string
  position?: string
  createdAt: string
  updatedAt: string
}

export enum UserStatus {
  ACTIVE = 'active',
  INACTIVE = 'inactive',
  LOCKED = 'locked'
}

export interface UserFormData {
  username: string
  email: string
  phone?: string
  realName?: string
  password?: string
  status: UserStatus
  roleIds: string[]
  department?: string
  position?: string
}

export interface UserQueryParams {
  page: number
  pageSize: number
  keyword?: string
  status?: UserStatus
  department?: string
}

export interface UserListResponse {
  list: User[]
  total: number
  page: number
  pageSize: number
}

// 角色相关类型
export interface Role {
  id: string
  name: string
  code: string
  description?: string
  permissions: Permission[]
  status: RoleStatus
  createdAt: string
  updatedAt: string
}

export enum RoleStatus {
  ACTIVE = 'active',
  INACTIVE = 'inactive'
}

export interface RoleFormData {
  name: string
  code: string
  description?: string
  permissionIds: string[]
  status: RoleStatus
}

export interface RoleQueryParams {
  page: number
  pageSize: number
  keyword?: string
  status?: RoleStatus
}

export interface RoleListResponse {
  list: Role[]
  total: number
  page: number
  pageSize: number
}

// 权限相关类型
export interface Permission {
  id: string
  name: string
  code: string
  type: PermissionType
  path?: string
  icon?: string
  component?: string
  sort: number
  parentId?: string
  children?: Permission[]
  status: PermissionStatus
  createdAt: string
  updatedAt: string
}

export enum PermissionType {
  MENU = 'menu',
  BUTTON = 'button',
  API = 'api'
}

export enum PermissionStatus {
  ACTIVE = 'active',
  INACTIVE = 'inactive'
}

export interface PermissionFormData {
  name: string
  code: string
  type: PermissionType
  path?: string
  icon?: string
  component?: string
  sort: number
  parentId?: string
  status: PermissionStatus
}

export interface PermissionTreeResponse {
  tree: Permission[]
}

// 登录相关类型
export interface LoginRequest {
  username: string
  password: string
  captcha?: string
}

export interface LoginResponse {
  token: string
  refreshToken?: string
  user: UserInfo
}

export interface UserInfo {
  id: string
  username: string
  email: string
  realName?: string
  avatar?: string
  roles: string[]
  permissions: string[]
}

// 审计日志相关类型
export interface AuditLog {
  id: string
  userId: string
  username: string
  action: string
  module: string
  method: string
  url: string
  ip: string
  userAgent: string
  params?: any
  result: AuditLogResult
  errorMessage?: string
  createdAt: string
}

export enum AuditLogResult {
  SUCCESS = 'success',
  FAILURE = 'failure'
}

export interface AuditLogQueryParams {
  page: number
  pageSize: number
  userId?: string
  action?: string
  module?: string
  result?: AuditLogResult
  startTime?: string
  endTime?: string
}

export interface AuditLogListResponse {
  list: AuditLog[]
  total: number
  page: number
  pageSize: number
}

// 通用响应类型
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

export interface PageResponse<T = any> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

// 路由相关类型
export interface RouteItem {
  path: string
  name: string
  component?: any
  redirect?: string
  meta?: {
    title: string
    icon?: string
    hidden?: boolean
    keepAlive?: boolean
    requiresAuth?: boolean
    permissions?: string[]
  }
  children?: RouteItem[]
}

// 菜单相关类型
export interface MenuItem {
  key: string
  label: string
  icon?: any
  path?: string
  children?: MenuItem[]
}
