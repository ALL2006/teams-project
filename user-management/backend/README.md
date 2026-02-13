# User Management System Backend

企业级用户管理系统后端，基于 Spring Boot 3.x + Spring Security + MyBatis-Plus + JWT + MySQL 实现。

## 技术栈

- **Java**: 17
- **Spring Boot**: 3.2.0
- **Spring Security**: 6.x
- **MyBatis-Plus**: 3.5.5
- **JWT**: 0.12.3
- **MySQL**: 8.0+
- **Redis**: (可选，用于缓存)
- **Swagger/OpenAPI**: 3.0

## 项目结构

```
backend/
├── src/main/
│   ├── java/com/teams/usermanagement/
│   │   ├── annotation/          # 自定义注解
│   │   ├── aspect/              # AOP 切面
│   │   ├── config/              # 配置类
│   │   ├── controller/          # 控制器层
│   │   ├── dto/                 # 数据传输对象
│   │   ├── entity/              # 实体类
│   │   ├── exception/           # 异常处理
│   │   ├── mapper/              # 数据访问层
│   │   ├── query/               # 查询条件对象
│   │   ├── security/            # 安全相关
│   │   ├── service/             # 服务层
│   │   ├── util/                # 工具类
│   │   ├── vo/                  # 视图对象
│   │   └── UserManagementApplication.java
│   └── resources/
│       ├── mapper/              # MyBatis XML 映射文件
│       ├── db/                  # 数据库脚本
│       ├── application.yml
│       ├── application-dev.yml
│       └── application-prod.yml
└── pom.xml
```

## 数据库表结构

### 核心表

| 表名 | 说明 |
|------|------|
| sys_user | 用户表 |
| sys_role | 角色表 |
| sys_permission | 权限表 |
| sys_department | 部门表 |
| sys_user_role | 用户角色关联表 |
| sys_role_permission | 角色权限关联表 |
| sys_audit_log | 审计日志表 |
| sys_operation_log | 操作日志表 |
| sys_login_log | 登录日志表 |

### 数据权限范围

| 值 | 说明 |
|----|------|
| 1 | 全部数据 |
| 2 | 自定义数据 |
| 3 | 本部门数据 |
| 4 | 本部门及以下数据 |
| 5 | 仅本人数据 |

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis (可选)

### 2. 初始化数据库

执行 SQL 脚本：

```bash
mysql -u root -p < src/main/resources/db/schema.sql
mysql -u root -p < src/main/resources/db/data.sql
```

### 3. 配置数据库

修改 `application.yml` 中的数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/user_management
    username: root
    password: your_password
```

### 4. 启动项目

```bash
mvn clean package
java -jar target/user-management-1.0.0.jar
```

或直接在 IDE 中运行 `UserManagementApplication`

### 5. 访问 API 文档

启动后访问 Swagger UI：http://localhost:8080/api/swagger-ui.html

## 默认账号

- 用户名: `admin`
- 密码: `admin123`

## API 接口说明

### 认证接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/auth/login | POST | 用户登录 |
| /api/auth/logout | POST | 用户登出 |
| /api/auth/refresh-token | POST | 刷新令牌 |
| /api/auth/current-user | GET | 获取当前用户信息 |
| /api/auth/change-password | POST | 修改密码 |

### 用户管理接口

| 接口 | 方法 | 说明 | 权限 |
|------|------|------|------|
| /api/user | GET | 查询用户列表 | user:query |
| /api/user/{id} | GET | 查询用户详情 | user:query |
| /api/user | POST | 创建用户 | user:create |
| /api/user/{id} | PUT | 更新用户 | user:update |
| /api/user/{id} | DELETE | 删除用户 | user:delete |
| /api/user/{id}/status | PUT | 更新用户状态 | user:update |
| /api/user/{id}/reset-password | PUT | 重置用户密码 | user:reset-password |
| /api/user/{id}/roles | PUT | 分配用户角色 | user:update |

### 角色管理接口

| 接口 | 方法 | 说明 | 权限 |
|------|------|------|------|
| /api/role | GET | 查询角色列表 | role:query |
| /api/role/all | GET | 查询所有角色 | role:query |
| /api/role/{id} | GET | 查询角色详情 | role:query |
| /api/role | POST | 创建角色 | role:create |
| /api/role/{id} | PUT | 更新角色 | role:update |
| /api/role/{id} | DELETE | 删除角色 | role:delete |
| /api/role/{id}/permissions | PUT | 分配角色权限 | role:assign-permission |

### 权限管理接口

| 接口 | 方法 | 说明 | 权限 |
|------|------|------|------|
| /api/permission/tree | GET | 查询权限树 | permission:query |
| /api/permission/type | GET | 按类型查询权限 | permission:query |
| /api/permission/menu | GET | 查询当前用户菜单权限 | permission:query |
| /api/permission | POST | 创建权限 | permission:create |
| /api/permission/{id} | PUT | 更新权限 | permission:update |
| /api/permission/{id} | DELETE | 删除权限 | permission:delete |

### 日志管理接口

| 接口 | 方法 | 说明 | 权限 |
|------|------|------|------|
| /api/log/audit | GET | 查询审计日志 | log:audit |
| /api/log/operation | GET | 查询操作日志 | log:operation |
| /api/log/login | GET | 查询登录日志 | log:login |
| /api/log/audit/clean | DELETE | 清理审计日志 | log:audit |
| /api/log/operation/clean | DELETE | 清理操作日志 | log:operation |
| /api/log/login/clean | DELETE | 清理登录日志 | log:login |

### 导入导出接口

| 接口 | 方法 | 说明 | 权限 |
|------|------|------|------|
| /api/user/import | POST | 导入用户 | user:import |
| /api/user/export | POST | 导出用户 | user:export |
| /api/user/template | GET | 下载导入模板 | - |

## JWT 认证流程

1. 客户端调用 `/api/auth/login` 接口登录
2. 服务器验证成功后返回 `accessToken` 和 `refreshToken`
3. 客户端在后续请求的 Header 中携带：`Authorization: Bearer {accessToken}`
4. Token 过期后使用 `refreshToken` 调用刷新接口获取新的 `accessToken`

## RBAC 权限说明

### 权限格式

- 菜单权限：如 `user:management`、`role:management`
- 操作权限：如 `user:create`、`user:update`、`user:delete`

### 权限注解使用

```java
@PreAuthorize("hasAuthority('user:create')")
public Result<Long> createUser(@RequestBody UserDTO userDTO) {
    // ...
}
```

### 数据权限

角色支持 5 种数据权限范围，通过 `data_scope` 字段控制。

## 审计日志

系统自动记录以下操作的审计日志：

- 用户管理（增删改）
- 角色管理（增删改）
- 权限管理（增删改）
- 部门管理（增删改）

审计日志包含：操作人、操作时间、IP地址、请求参数、响应数据等。

## 开发规范

### 统一响应格式

```json
{
  "code": 200,
  "message": "Success",
  "data": {},
  "timestamp": "2024-01-01 12:00:00"
}
```

### 统一异常处理

- `BusinessException`: 业务异常
- `MethodArgumentNotValidException`: 参数校验异常
- `AuthenticationException`: 认证异常
- `AccessDeniedException`: 权限异常

## 生产环境配置

1. 修改 JWT 密钥
2. 配置数据库连接池参数
3. 启用 Redis 缓存
4. 配置日志输出路径
5. 设置合理的 Token 过期时间

## 许可证

Apache License 2.0
