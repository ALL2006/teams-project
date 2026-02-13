@echo off
REM Agent Teams 启动脚本 (Windows)
REM Agent Teams 已通过配置文件启用

setlocal

set PROJECT_DIR=E:\工作区\teams-project

echo ============================================================
echo 🚀 Agent Teams 配置完成
echo ============================================================
echo.

echo ✅ Agent Teams 已启用
echo    配置文件: %USERPROFILE%\.claude\settings.local.json
echo    环境变量: CLAUDE_CODE_EXPERIMENTAL_AGENT_TEAMS=1
echo    Teammate 模式: in-process
echo.

echo ============================================================
echo 📋 如何使用 Agent Teams
echo ============================================================
echo.
echo 方式 1: 自然语言创建团队（推荐）
echo.
echo   在 Claude Code 中输入：
echo   --------------------------------------------------------
echo   创建一个代理团队来开发用户管理系统。
echo   需要 3 个队友：
echo   - Backend Developer: 负责 Spring Boot 后端开发
echo   - Frontend Developer: 负责 Vue 3 前端开发
echo   - Test Engineer: 负责测试用例编写
echo   --------------------------------------------------------
echo.

echo 方式 2: 使用角色提示词
echo.
echo   1. 在 Claude Code 中创建团队
echo   2. 为每个队友指定对应的角色提示词
echo   3. 提示词文件位于: %PROJECT_DIR%\prompts\
echo.
echo   可用角色:
echo   - team-lead.md      (Team Lead / 协调者)
echo   - backend-dev.md    (Backend Developer / 后端开发)
echo   - frontend-dev.md   (Frontend Developer / 前端开发)
echo   - test-engineer.md  (Test Engineer / 测试工程师)
echo.

echo ============================================================
echo 🎮 团队控制快捷键
echo ============================================================
echo.
echo   Shift+Up/Down   - 选择队友并发送消息
echo   Enter           - 查看队友的会话
echo   Escape          - 中断队友的当前操作
echo   Ctrl+T          - 切换任务列表
echo   Shift+Tab       - 进入委托模式
echo.

echo ============================================================
echo 💡 使用示例
echo ============================================================
echo.
echo 创建队友:
echo   创建一个后端开发队友，使用 Spring Boot 框架
echo.
echo 关闭队友:
echo   请后端开发队友关闭
echo.
echo 清理团队:
echo   清理团队资源
echo.

echo ============================================================
echo 📚 参考资源
echo ============================================================
echo.
echo - Official Docs: https://code.claude.com/docs/en/agent-teams
echo - Medium Guide: https://darasoba.medium.com/how-to-set-up-and-use-claude-code-agent-teams
echo.

pause
