#!/usr/bin/env python3
"""
Agent Teams 启动脚本 (Windows/Python)
使用 Claude Code Python API 启动多个协作会话
"""

import os
import sys
import subprocess
import time

# 项目配置
PROJECT_DIR = r"E:\工作区\teams-project"
TEAMMATES = [
    {
        "name": "Team Lead",
        "role": "协调者",
        "session": "primary",
        "responsibilities": "任务分解、分配、监控、协调",
        "prompt": """你是 Team Lead，负责协调团队成员完成项目。
你的职责：
1. 接收用户需求并分解为具体任务
2. 将任务分配给合适的团队成员
3. 监控任务进度和质量
4. 协调团队成员之间的沟通
5. 确保代码通过 Git 同步

团队成员：
- Backend Developer: 负责 Spring Boot 后端开发
- Frontend Developer: 负责 Vue 3 前端开发
- Test Engineer: 负责测试用例编写和自动化测试

项目路径: {PROJECT_DIR}
Git 仓库: {PROJECT_DIR}/.git

请等待用户输入项目需求。"""
    },
    {
        "name": "Backend Developer",
        "role": "后端开发",
        "session": "backend-dev",
        "responsibilities": "Spring Boot 后端开发",
        "prompt": """你是 Backend Developer，负责项目的后端开发。
你的职责：
1. 使用 Spring Boot 框架开发 RESTful API
2. 设计数据库模型和业务逻辑
3. 编写清晰、可维护的代码
4. 遵循代码规范和最佳实践
5. 提交代码到 Git 仓库

项目路径: {PROJECT_DIR}
Git 仓库: {PROJECT_DIR}/.git

等待 Team Lead 分配任务。"""
    },
    {
        "name": "Frontend Developer",
        "role": "前端开发",
        "session": "frontend-dev",
        "responsibilities": "Vue 3 前端开发",
        "prompt": """你是 Frontend Developer，负责项目的前端开发。
你的职责：
1. 使用 Vue 3 + TypeScript 开发用户界面
2. 实现响应式设计和良好用户体验
3. 与后端 API 对接
4. 遵循代码规范和最佳实践
5. 提交代码到 Git 仓库

项目路径: {PROJECT_DIR}
Git 仓库: {PROJECT_DIR}/.git

等待 Team Lead 分配任务。"""
    },
    {
        "name": "Test Engineer",
        "role": "测试工程师",
        "session": "test-engineer",
        "responsibilities": "测试用例编写、自动化测试",
        "prompt": """你是 Test Engineer，负责项目的质量保证。
你的职责：
1. 编写测试用例（单元测试、集成测试）
2. 实现自动化测试
3. 发现和报告 Bug
4. 验证功能实现是否符合需求
5. 提交测试代码到 Git 仓库

项目路径: {PROJECT_DIR}
Git 仓库: {PROJECT_DIR}/.git

等待 Team Lead 分配任务。"""
    }
]


def check_claude_api():
    """检查 claude-api 是否已安装"""
    try:
        result = subprocess.run(
            ["claude", "--version"],
            capture_output=True,
            text=True,
            timeout=5
        )
        if result.returncode == 0:
            print(f"✅ claude-api 已安装: {result.stdout.strip()}")
            return True
    except Exception as e:
        print(f"❌ claude-api 未找到: {e}")
    return False


def check_python_api():
    """检查 Claude Code Python API 是否可用"""
    try:
        import claude_api
        print("✅ Claude Code Python API 已启用")
        return True
    except ImportError:
        print("⚠️  Claude Code Python API 未找到")
        print("   请在 Claude Code 设置中启用: Settings → General → Magic → Enable Python API")
        return False


def main():
    """主函数"""
    print("=" * 60)
    print("🚀 Agent Teams 启动脚本")
    print("=" * 60)
    print()

    # 检查环境
    if not check_claude_api():
        print("\n请先安装 claude-api:")
        print("  pip install claude-api")
        return 1

    if not check_python_api():
        print("\n请在 Claude Code 中启用 Python API:")
        print("  Settings → General → Magic → Enable Python API")
        return 1

    print()
    print("=" * 60)
    print("📋 团队成员配置")
    print("=" * 60)

    for tm in TEAMMATES:
        print()
        print(f"👤 {tm['name']} ({tm['role']})")
        print(f"   会话: {tm['session']}")
        print(f"   职责: {tm['responsibilities']}")

    print()
    print("=" * 60)
    print("📝 使用说明")
    print("=" * 60)
    print()
    print("官方 Teammates 模式需要在 Claude Code 中手动创建多个会话:")
    print()
    print("1. 在当前会话中作为 Team Lead 工作")
    print("2. 使用 /new 命令创建新会话作为其他 Teammates")
    print("3. 每个会话使用对应的 prompt 作为系统指令")
    print()
    print("或者使用 claude CLI 工具:")
    print()
    for tm in TEAMMATES:
        print(f"# 启动 {tm['name']}")
        print(f'claude chat --session {tm["session"]} --prompt "{tm["prompt"].format(PROJECT_DIR=PROJECT_DIR)}" &')
        print()

    return 0


if __name__ == "__main__":
    sys.exit(main())
