# Agent Teams Project

使用 Claude Code 官方 Agent Teams 功能的多代理协作开发项目。

## 配置说明

Agent Teams 已通过以下配置启用：
- 环境变量 `CLAUDE_CODE_EXPERIMENTAL_AGENT_TEAMS=1` 已设置
- Teammate 模式设置为 `in-process`（Windows 推荐）

## 如何使用 Agent Teams

### 方式 1: 自然语言创建团队（推荐）

直接在 Claude Code 中描述你的需求：

```
创建一个代理团队来开发一个用户管理系统。
需要 3 个队友：
- Backend Developer: 负责 Spring Boot 后端开发
- Frontend Developer: 负责 Vue 3 前端开发
- Test Engineer: 负责测试用例编写和自动化测试
```

### 方式 2: 指定队友和模型

```
创建一个有 4 个队友的团队来并行重构这些模块。
每个队友使用 Sonnet 模型。
```

### 团队成员角色提示词

参考 [prompts/](prompts/) 目录中的角色定义：

- [Team Lead (协调者)](prompts/team-lead.md)
- [Backend Developer (后端开发)](prompts/backend-dev.md)
- [Frontend Developer (前端开发)](prompts/frontend-dev.md)
- [Test Engineer (测试工程师)](prompts/test-engineer.md)

## 团队控制

### 使用快捷键

- **Shift+Up/Down**: 选择队友并发送消息
- **Enter**: 查看队友的会话
- **Escape**: 中断队友的当前操作
- **Ctrl+T**: 切换任务列表
- **Shift+Tab**: 进入委托模式（仅协调）

### 常用命令

```
# 创建队友
创建一个后端开发队友，使用 Spring Boot 框架

# 要求队友关闭
请后端开发队友关闭

# 清理团队
清理团队资源

# 委托模式（仅协调）
进入委托模式
```

## 项目配置

- 项目路径: `E:\工作区\teams-project`
- Git 仓库: `E:\工作区\teams-project\.git`
- 配置文件: `C:/Users/H3123/.claude/settings.local.json`

## 参考资源

- [Official Agent Teams Documentation](https://code.claude.com/docs/en/agent-teams)
- [How to Set Up and Use Claude Code Agent Teams](https://darasoba.medium.com/how-to-set-up-and-use-claude-code-agent-teams-and-actually-get-great-results-9a34f8648f6d)
