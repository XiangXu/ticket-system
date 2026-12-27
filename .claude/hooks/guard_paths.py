#!/usr/bin/env python3
"""Limits which directories each agent can change. Exit code 2 blocks the call, and stderr is returned to the agent as the reason.

Only covers the Edit/Write tools, not Bash commands that write files, so the reviewer also checks for out-of-scope changes.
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
        return  # Normal sessions that you start yourself are not restricted

    tool_input = event["tool_input"]
    path = tool_input.get("file_path") or tool_input["notebook_path"]
    root = os.path.realpath(os.environ["CLAUDE_PROJECT_DIR"])
    target = os.path.realpath(os.path.join(event["cwd"], path))
    relative = os.path.relpath(target, root)
    # Judge files in a worktree by their location in the repository
    relative = re.sub(r"^\.claude/worktrees/[^/]+/", "", relative)

    if not relative.startswith(ALLOWED[agent]):
        scope = ", ".join(ALLOWED[agent]) or "none (read-only)"
        message = f"{agent} cannot change {relative}. Allowed directories: {scope}. To change anything else, report it to the orchestrator."
        print(message, file=sys.stderr)
        sys.exit(2)


if __name__ == "__main__":
    try:
        main()
    except Exception as error:  # Block when the check fails, rather than allow
        print(f"guard_paths error: {error!r}", file=sys.stderr)
        sys.exit(2)
