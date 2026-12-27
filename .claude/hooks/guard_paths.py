#!/usr/bin/env python3
"""限制每个 agent 能改的目录。退出码 2 表示拦截，stderr 会作为原因返回给 agent。

只管 Edit/Write 工具，管不到 Bash 里的写文件命令，所以 reviewer 还会检查越界改动。
"""
import json
import os
import re
import sys

ALLOWED = {
    "orchestrator": ("contracts/", "docs/tasks/"),
    "designer": ("docs/design/",),
    "db": ("db/",),
    "backend": ("backend/",),
    "frontend": ("frontend/",),
    "reviewer": (),
}


def main() -> None:
    event = json.load(sys.stdin)
    agent = event.get("agent_type")
    if agent not in ALLOWED:
        return  # 你自己开的普通会话不受限制

    tool_input = event["tool_input"]
    path = tool_input.get("file_path") or tool_input["notebook_path"]
    root = os.path.realpath(os.environ["CLAUDE_PROJECT_DIR"])
    target = os.path.realpath(os.path.join(event["cwd"], path))
    relative = os.path.relpath(target, root)
    # worktree 里的文件按它在仓库中的位置判断
    relative = re.sub(r"^\.claude/worktrees/[^/]+/", "", relative)

    if not relative.startswith(ALLOWED[agent]):
        scope = "、".join(ALLOWED[agent]) or "无（只读）"
        message = f"{agent} 不能修改 {relative}。允许的目录：{scope}。需要改别处时，请报告给 orchestrator。"
        print(message, file=sys.stderr)
        sys.exit(2)


if __name__ == "__main__":
    try:
        main()
    except Exception as error:  # 判断不了就拦下，不放行
        print(f"guard_paths 出错：{error!r}", file=sys.stderr)
        sys.exit(2)
