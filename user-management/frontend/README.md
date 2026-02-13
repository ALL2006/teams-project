# 用户管理系统前端

基于 Vue 3 + TypeScript + Ant Design Vue 的用户管理系统前端项目。

## 技术栈

- **框架**: Vue 3 (Composition API)
- **语言**: TypeScript
- **构建工具**: Vite
- **UI 组件库**: Ant Design Vue 4
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP 客户端**: Axios
- **Excel 处理**: XLSX
- **日期处理**: Day.js

## 功能模块

### 1. 登录页面 (`/login`)
- 用户名密码登录
- JWT Token 认证
- 路由守卫验证

### 2. 首页仪表盘 (`/dashboard`)
- 统计数据展示
- 最近操作日志
- 系统信息

### 3. 用户管理 (`/users`)
- 用户列表（表格、分页、搜索）
- 新增/编辑用户
- 删除用户（单删、批量删除）
- 重置密码
- 批量导入用户（Excel）
- 用户状态管理

### 4. 角色管理 (`/roles`)
- 角色列表
- 新增/编辑角色
- 删除角色
- 角色权限配置（树形选择器）

### 5. 权限管理 (`/permissions`)
- 权限树形展示
- 新增/编辑权限
- 删除权限
- 权限类型：菜单、按钮、API

### 6. 审计日志 (`/audit-logs`)
- 操作日志列表
- 按用户/时间/操作类型筛选
- 日志详情查看
- 导出日志

### 7. 个人中心 (`/profile`)
- 个人信息展示
- 编辑资料
- 修改密码

## 项目结构

```
frontend/
├── public/                    # 静态资源
│   └── logo.svg
├── src/
│   ├── api/                   # API 接口模块
│   │   ├── index.ts          # 统一导出
│   │   ├── user.ts           # 用户相关接口
│   │   ├── role.ts           # 角色相关接口
│   │   ├── permission.ts     # 权限相关接口
│   │   ├── auth.ts           # 认证相关接口
│   │   └── audit.ts          # 审计日志接口
│   ├── assets/               # 资源文件
│   ├── layouts/              # 布局组件
│   │   └── MainLayout.vue   # 主布局
│   ├── router/               # 路由配置
│   │   └── index.ts
│   ├── stores/               # Pinia 状态管理
│   │   ├── index.ts
│   │   ├── user.ts          # 用户状态
│   │   ├── app.ts           # 应用状态
│   │   └── permission.ts    # 权限状态
│   ├── types/                # TypeScript 类型定义
│   │   └── index.ts
│   ├── utils/                # 工具函数
│   │   ├── request.ts       # Axios 封装
│   │   └── index.ts         # 通用工具
│   ├── views/                # 页面组件
│   │   ├── login/           # 登录页
│   │   ├── dashboard/       # 首页仪表盘
│   │   ├── users/           # 用户管理
│   │   ├── roles/           # 角色管理
│   │   ├── permissions/     # 权限管理
│   │   ├── audit-logs/      # 审计日志
│   │   ├── profile/         # 个人中心
│   │   └── error/           # 错误页面
│   ├── App.vue              # 根组件
│   ├── main.ts              # 入口文件
│   └── vite-env.d.ts        # Vite 类型声明
├── index.html
├── package.json
├── tsconfig.json
├── vite.config.ts
└── README.md
```

## 安装和运行

### 安装依赖
```bash
npm install
```

### 开发模式
```bash
npm run dev
```

### 构建生产版本
```bash
npm run build
```

### 预览生产版本
```bash
npm run preview
```

## 需要后端提供的 API 接口

### 认证相关 `/api/auth`

| 方法 | 路径 | 说明 | 请求体 | 响应 |
|------|------|------|--------|------|
| POST | `/auth/login` | 用户登录 | `{ username, password }` | `{ token, user }` |
| POST | `/auth/logout` | 用户登出 | - | - |
| GET | `/auth/me` | 获取当前用户信息 | - | `UserInfo` |
| POST | `/auth/refresh-token` | 刷新 Token | `{ refreshToken }` | `{ token, refreshToken }` |
| POST | `/auth/change-password` | 修改密码 | `{ oldPassword, newPassword }` | - |
| GET | `/auth/captcha` | 获取验证码 | - | `{ captchaId, image }` |

### 用户管理 `/api/users`

| 方法 | 路径 | 说明 | 请求体 | 响应 |
|------|------|------|--------|------|
| GET | `/users` | 获取用户列表 | `UserQueryParams` | `UserListResponse` |
| GET | `/users/:id` | 获取用户详情 | - | `User` |
| POST | `/users` | 创建用户 | `UserFormData` | `User` |
| PUT | `/users/:id` | 更新用户 | `Partial<UserFormData>` | `User` |
| DELETE | `/users/:id` | 删除用户 | - | - |
| DELETE | `/users/batch` | 批量删除用户 | `{ ids }` | - |
| PATCH | `/users/:id/status` | 修改用户状态 | `{ status }` | `User` |
| POST | `/users/:id/reset-password` | 重置用户密码 | `{ newPassword }` | - |
| POST | `/users/import` | 批量导入用户 | FormData | - |
| GET | `/users/export` | 导出用户数据 | `UserQueryParams` | Blob |
| GET | `/users/export-template` | 导出用户模板 | - | Blob |
| GET | `/users/all` | 获取所有用户（不分页） | - | `User[]` |

### 角色管理 `/api/roles`

| 方法 | 路径 | 说明 | 请求体 | 响应 |
|------|------|------|--------|------|
| GET | `/roles` | 获取角色列表 | `RoleQueryParams` | `RoleListResponse` |
| GET | `/roles/:id` | 获取角色详情 | - | `Role` |
| POST | `/roles` | 创建角色 | `RoleFormData` | `Role` |
| PUT | `/roles/:id` | 更新角色 | `Partial<RoleFormData>` | `Role` |
| DELETE | `/roles/:id` | 删除角色 | - | - |
| PATCH | `/roles/:id/status` | 修改角色状态 | `{ status }` | `Role` |
| GET | `/roles/all` | 获取所有角色 | - | `Role[]` |
| POST | `/roles/:roleId/permissions` | 为角色分配权限 | `{ permissionIds }` | `Role` |
| GET | `/roles/:roleId/permissions` | 获取角色权限 | - | `string[]` |

### 权限管理 `/api/permissions`

| 方法 | 路径 | 说明 | 请求体 | 响应 |
|------|------|------|--------|------|
| GET | `/permissions/tree` | 获取权限树 | - | `Permission[]` |
| GET | `/permissions` | 获取权限列表（平铺） | - | `Permission[]` |
| GET | `/permissions/:id` | 获取权限详情 | - | `Permission` |
| POST | `/permissions` | 创建权限 | `PermissionFormData` | `Permission` |
| PUT | `/permissions/:id` | 更新权限 | `Partial<PermissionFormData>` | `Permission` |
| DELETE | `/permissions/:id` | 删除权限 | - | - |
| PATCH | `/permissions/:id/status` | 修改权限状态 | `{ status }` | `Permission` |
| PATCH | `/permissions/:id/move` | 移动权限 | `{ parentId }` | `Permission` |

### 审计日志 `/api/audit-logs`

| 方法 | 路径 | 说明 | 请求体 | 响应 |
|------|------|------|--------|------|
| GET | `/audit-logs` | 获取审计日志列表 | `AuditLogQueryParams` | `AuditLogListResponse` |
| GET | `/audit-logs/:id` | 获取审计日志详情 | - | `AuditLog` |
| GET | `/audit-logs/export` | 导出审计日志 | `AuditLogQueryParams` | Blob |
| GET | `/audit-logs/action-types` | 获取操作类型列表 | - | `string[]` |
| GET | `/audit-logs/module-types` | 获取模块列表 | - | `string[]` |

## 响应格式

成功响应：
```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

错误响应：
```json
{
  "code": 400/401/403/404/500,
  "message": "错误信息"
}
```

## 认证方式

使用 JWT Token 认证，在请求头中携带：

```
Authorization: Bearer {token}
```

## 默认账号

- 用户名: `admin`
- 密码: `123456`
