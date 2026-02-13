@echo off
REM Agent Teams 启动脚本 (Windows)
REM 使用 Claude Code Python API 启动多个协作会话

setlocal

set PROJECT_DIR=E:\工作区\teams-project

echo ============================================================
echo 🚀 Agent Teams 启动脚本
echo ============================================================
echo.

REM 检查 claude-api 是否已安装
claude --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ claude-api 未安装
    echo 请先安装: pip install claude-api
    pause
    exit /b 1
)

echo ✅ claude-api 已安装
echo.

echo ============================================================
echo 📋 团队成员
echo ============================================================
echo.
echo 👑 Team Lead (协调者)
echo    职责: 任务分解、分配、监控、协调
echo    Prompt: %PROJECT_DIR%\prompts\team-lead.md
echo.
echo 👨‍💻 Backend Developer (后端开发)
echo    职责: Spring Boot 后端开发
echo    Prompt: %PROJECT_DIR%\prompts\backend-dev.md
echo.
echo 🎨 Frontend Developer (前端开发)
echo    职责: Vue 3 前端开发
echo    Prompt: %PROJECT_DIR%\prompts\frontend-dev.md
echo.
echo 🧪 Test Engineer (测试工程师)
echo    职责: 测试用例编写、自动化测试
echo    Prompt: %PROJECT_DIR%\prompts\test-engineer.md
echo.

echo ============================================================
echo 📝 使用方式
echo ============================================================
echo.
echo 方式 1: 在 Claude Code 中使用 /new 命令创建新会话
echo   1. 当前会话作为 Team Lead
echo   2. 输入 /new 创建新会话
echo   3. 在新会话中使用对应的 prompt 文件内容作为系统指令
echo.
echo 方式 2: 使用 claude CLI (需要分别启动)
echo   启动 Team Lead:
echo   claude chat --session team-lead
echo.
echo   启动 Backend Developer:
echo   claude chat --session backend-dev
echo.
echo   启动 Frontend Developer:
echo   claude chat --session frontend-dev
echo.
echo   启动 Test Engineer:
echo   claude chat --session test-engineer
echo.
echo ============================================================
echo 💡 提示
echo ============================================================
echo.
echo - 所有团队成员共享 Git 仓库: %PROJECT_DIR%\.git
echo - 使用 git status 查看其他成员的代码变更
echo - 使用 git pull 同步最新代码
echo - 使用 git push/pull 实现代码共享
echo.

pause
