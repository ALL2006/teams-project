# User Management System - Test Plan

## 1. 测试概述

### 1.1 测试范围
本测试计划涵盖用户管理系统的完整功能测试，包括：
- 后端单元测试（Service 层）
- 后端集成测试（Controller 层）
- 前端单元测试（组件和 Store）
- E2E 测试（端到端业务流程）

### 1.2 测试目标
- 确保系统功能符合需求规格
- 达到 80% 以上的代码覆盖率
- 验证用户权限和安全性
- 保证数据导入导出功能的准确性
- 确保跨浏览器兼容性

## 2. 后端测试

### 2.1 Service 层单元测试

#### UserServiceTest
| 测试用例 | 描述 | 预期结果 |
|---------|------|---------|
| getAllUsersWithPagination | 分页获取所有用户 | 返回分页用户列表 |
| searchUsersByKeyword | 关键词搜索用户 | 返回匹配用户列表 |
| getUserById | 根据ID获取用户 | 返回指定用户信息 |
| getUserById (失败) | 获取不存在的用户 | 抛出 ResourceNotFoundException |
| getUserByUsername | 根据用户名获取用户 | 返回指定用户信息 |
| createUser | 创建新用户 | 用户创建成功，密码加密 |
| createUser (重复用户名) | 创建重复用户名的用户 | 抛出 DuplicateResourceException |
| createUser (重复邮箱) | 创建重复邮箱的用户 | 抛出 DuplicateResourceException |
| updateUser | 更新用户信息 | 用户信息更新成功 |
| updateUser (不存在) | 更新不存在的用户 | 抛出 ResourceNotFoundException |
| deleteUser | 删除用户 | 用户删除成功 |
| deleteUser (不存在) | 删除不存在的用户 | 抛出 ResourceNotFoundException |
| updateUserStatus | 更新用户状态 | 用户状态更新成功 |
| getUsersByStatus | 按状态获取用户 | 返回指定状态用户列表 |
| getUsersByDepartment | 按部门获取用户 | 返回指定部门用户列表 |
| getUserCount | 获取用户总数 | 返回用户总数 |

#### AuthServiceTest
| 测试用例 | 描述 | 预期结果 |
|---------|------|---------|
| loginSuccessfully | 正确凭证登录 | 登录成功，返回 Token |
| loginWithInvalidCredentials | 错误凭证登录 | 抛出 InvalidCredentialsException |
| loginWithDisabledAccount | 禁用账户登录 | 抛出 UserAccountException |
| loginWithLockedAccount | 锁定账户登录 | 抛出 UserAccountException |
| loginWithInactiveAccount | 非活动账户登录 | 抛出 UserAccountException |
| registerSuccessfully | 注册新用户 | 注册成功 |
| registerWithDuplicateUsername | 重复用户名注册 | 抛出 InvalidCredentialsException |
| refreshTokenSuccessfully | 刷新 Token | 返回新 Token |
| refreshTokenWithInvalidToken | 无效 Token 刷新 | 抛出 InvalidCredentialsException |

#### RoleServiceTest
| 测试用例 | 描述 | 预期结果 |
|---------|------|---------|
| getAllRoles | 获取所有角色 | 返回角色列表 |
| getRoleById | 根据ID获取角色 | 返回指定角色 |
| getRoleById (不存在) | 获取不存在的角色 | 抛出 ResourceNotFoundException |
| createRole | 创建新角色 | 角色创建成功 |
| createRole (重复) | 创建重复角色 | 抛出 DuplicateResourceException |
| updateRole | 更新角色 | 角色更新成功 |
| deleteRole | 删除角色 | 角色删除成功 |
| assignRoleToUser | 给用户分配角色 | 角色分配成功 |
| removeRoleFromUser | 移除用户角色 | 角色移除成功 |
| getUserPermissions | 获取用户权限 | 返回权限列表 |

### 2.2 Controller 层集成测试

#### UserControllerIT
| 测试用例 | 描述 | 预期结果 |
|---------|------|---------|
| getAllUsersWithPagination | GET /api/users | 返回 200，分页数据 |
| searchUsers | GET /api/users/search | 返回 200，搜索结果 |
| getUserById | GET /api/users/{id} | 返回 200，用户数据 |
| getUserByUsername | GET /api/users/username/{username} | 返回 200，用户数据 |
| createUser | POST /api/users | 返回 201，创建成功 |
| createUser (重复) | POST /api/users (重复用户名) | 返回 409，冲突错误 |
| validateRequiredFields | POST /api/users (缺少必填) | 返回 400，验证错误 |
| updateUser | PUT /api/users/{id} | 返回 200，更新成功 |
| deleteUser | DELETE /api/users/{id} | 返回 200，删除成功 |
| updateUserStatus | PATCH /api/users/{id}/status | 返回 200，状态更新 |
| getUsersByStatus | GET /api/users/status/{status} | 返回 200，用户列表 |
| getUsersByDepartment | GET /api/users/department/{dept} | 返回 200，用户列表 |
| getUserCount | GET /api/users/count | 返回 200，用户数量 |
| unauthorizedAccess | 未授权访问 | 返回 401，未授权 |
| forbiddenAccess | 权限不足 | 返回 403，禁止访问 |

#### AuthControllerIT
| 测试用例 | 描述 | 预期结果 |
|---------|------|---------|
| loginSuccessfully | POST /api/auth/login | 返回 200，登录成功 |
| loginWithInvalidUsername | 错误用户名登录 | 返回 401，认证失败 |
| loginWithInvalidPassword | 错误密码登录 | 返回 401，认证失败 |
| loginWithDisabledAccount | 禁用账户登录 | 返回 403，账户禁用 |
| loginWithLockedAccount | 锁定账户登录 | 返回 403，账户锁定 |
| registerSuccessfully | POST /api/auth/register | 返回 201，注册成功 |
| registerWithDuplicateUsername | 重复用户名注册 | 返回 400，验证失败 |
| registerWithDuplicateEmail | 重复邮箱注册 | 返回 400，验证失败 |
| validateLoginFields | 登录字段验证 | 返回 400，验证失败 |
| validateRegistrationFields | 注册字段验证 | 返回 400，验证失败 |
| validateEmailFormat | 邮箱格式验证 | 返回 400，验证失败 |
| validatePasswordLength | 密码长度验证 | 返回 400，验证失败 |
| validateUsernameFormat | 用户名格式验证 | 返回 400，验证失败 |

## 3. 前端测试

### 3.1 组件单元测试

#### UserList.spec.js
| 测试套件 | 测试用例 |
|---------|---------|
| 组件渲染 | 渲染用户列表容器、搜索框、添加按钮、表格 |
| 用户显示 | 显示用户数据、加载状态、空状态 |
| 搜索功能 | 关键词过滤、清除搜索 |
| 用户操作 | 打开编辑弹窗、删除确认、打开创建弹窗 |
| 分页 | 显示分页组件、页码切换、每页数量切换 |
| 状态显示 | 活跃状态样式、非活跃状态样式 |
| 错误处理 | 错误消息显示 |

#### UserForm.spec.js
| 测试套件 | 测试用例 |
|---------|---------|
| 创建模式 | 表单渲染、必填字段、字段验证、提交事件 |
| 编辑模式 | 表单渲染、数据填充、不显示密码字段、更新事件 |
| 表单验证 | 用户名格式、用户名长度、邮箱格式、密码长度 |
| 表单操作 | 取消按钮、重置按钮、提交禁用状态 |
| 部门与职位 | 部门下拉框、职位输入、按部门过滤职位 |
| 角色选择 | 角色选择器、多角色选择 |

#### LoginForm.spec.js
| 测试套件 | 测试用例 |
|---------|---------|
| 组件渲染 | 表单渲染、用户名输入、密码输入、提交按钮 |
| 表单验证 | 必填字段验证、错误消息显示 |
| 登录功能 | 调用登录接口、加载状态、错误处理、成功跳转 |
| 密码可见性 | 切换密码显示、输入框类型变化 |
| 记住我 | 复选框切换、保存凭证到本地存储 |
| 表单重置 | 成功后重置表单 |
| 键盘支持 | Enter 键提交 |

### 3.2 Store 单元测试

#### user.spec.js
| 测试套件 | 测试用例 |
|---------|---------|
| 初始状态 | 初始值验证 |
| 获取用户 | 成功获取、加载状态、错误处理、分页参数 |
| 创建用户 | 成功创建、错误处理、刷新列表 |
| 更新用户 | 成功更新、错误处理 |
| 删除用户 | 成功删除、错误处理 |
| 更新状态 | 成功更新状态、请求参数验证 |
| 搜索用户 | 关键词搜索、清除搜索 |
| 分页 | 切换页码、切换每页数量、搜索时重置页码 |
| 获取单个用户 | 根据 ID 获取、根据用户名获取 |

#### auth.spec.js
| 测试套件 | 测试用例 |
|---------|---------|
| 初始状态 | 初始值验证 |
| 登录 | 成功登录、保存到本地存储、加载状态、错误处理 |
| 登出 | 清除状态、清除本地存储 |
| 注册 | 成功注册、错误处理 |
| 刷新令牌 | 成功刷新、失败时登出 |
| 检查认证 | 恢复认证状态、处理损坏数据 |
| 更新资料 | 成功更新、同步到本地存储 |
| 修改密码 | 成功修改、错误处理 |
| Getters | 显示名称、用户首字母 |

## 4. E2E 测试

### 4.1 用户认证流程
- 显示登录表单
- 验证空字段错误
- 有效凭证登录成功
- 无效凭证错误消息
- 切换密码可见性
- 记住用户名功能
- 已认证用户重定向
- 忘记密码流程
- 会话管理（登出）
- 处理令牌过期
- 注册新用户
- 验证密码确认

### 4.2 用户 CRUD 操作
- 显示用户列表
- 关键词搜索用户
- 分页浏览用户
- 加载状态显示
- 空状态显示
- 打开创建用户弹窗
- 创建新用户成功
- 验证必填字段
- 验证邮箱格式
- 打开编辑用户弹窗
- 更新用户成功
- 显示删除确认
- 删除用户成功
- 取消删除操作
- 更新用户状态
- 按状态筛选用户
- 按部门筛选用户

### 4.3 角色权限配置
- 显示角色列表
- 创建新角色
- 编辑现有角色
- 删除角色
- 显示角色权限
- 为角色分配权限
- 给用户分配角色
- 移除用户角色
- 显示用户角色
- 验证用户权限
- 按资源筛选权限
- 无权限拒绝访问
- 无权限隐藏操作按钮

### 4.4 数据导入导出
- 导出用户到 Excel
- 导出筛选数据
- 显示导出成功通知
- 处理导出错误
- 打开导入弹窗
- 从 Excel 导入用户
- 验证文件格式
- 显示导入预览
- 处理导入错误
- 取消导入操作
- 显示导入进度
- 批量删除操作
- 批量状态更新

## 5. 测试用例统计

### 5.1 后端单元测试
| 类别 | 测试用例数 |
|------|-----------|
| UserService | 18 |
| AuthService | 11 |
| RoleService | 12 |
| DataExportService | 4 |
| DataImportService | 8 |
| **总计** | **53** |

### 5.2 后端集成测试
| 类别 | 测试用例数 |
|------|-----------|
| UserController | 15 |
| AuthController | 13 |
| **总计** | **28** |

### 5.3 前端单元测试
| 类别 | 测试用例数 |
|------|-----------|
| UserList 组件 | 21 |
| UserForm 组件 | 28 |
| LoginForm 组件 | 24 |
| User Store | 21 |
| Auth Store | 23 |
| **总计** | **117** |

### 5.4 E2E 测试
| 类别 | 测试用例数 |
|------|-----------|
| 用户认证 | 12 |
| 用户 CRUD | 20 |
| 角色权限 | 15 |
| 数据导入导出 | 15 |
| **总计** | **62** |

### 5.5 总计
| 层级 | 测试用例数 |
|------|-----------|
| 后端测试 | 81 |
| 前端测试 | 117 |
| E2E 测试 | 62 |
| **总计** | **260** |

## 6. 测试覆盖率目标

### 6.1 后端覆盖率目标
| 指标 | 目标值 |
|------|--------|
| 行覆盖率 | ≥ 80% |
| 分支覆盖率 | ≥ 75% |
| 方法覆盖率 | ≥ 85% |
| 类覆盖率 | ≥ 80% |

### 6.2 前端覆盖率目标
| 指标 | 目标值 |
|------|--------|
| 行覆盖率 | ≥ 80% |
| 分支覆盖率 | ≥ 75% |
| 函数覆盖率 | ≥ 85% |
| 语句覆盖率 | ≥ 80% |

## 7. 测试执行计划

### 7.1 测试环境
- 后端：Java 17, Spring Boot 3.2, H2 数据库
- 前端：Node.js 18+, Vue 3, Vite
- E2E：Playwright, Chrome, Firefox, Safari

### 7.2 测试执行顺序
1. 后端单元测试
2. 后端集成测试
3. 前端单元测试
4. E2E 测试

### 7.3 持续集成
- 每次代码提交自动运行单元测试
- 合并到主分支前运行完整测试套件
- E2E 测试在 Pull Request 时运行
- 生成覆盖率报告并归档
