# 工单系统

练习多 agent 协作的项目：Angular 22、Spring Boot 4、Oracle 23ai、Docker。

## 第一次运行

```bash
mv setup/claude .claude && mv setup/github .github && rmdir setup
cp .env.example .env
git init -b main && git add . && git commit -m "chore: 项目骨架"
docker compose up --build
```

第一行启用 agent 配置和 CI：里面有会自动运行的 hook，移动前可以先看一眼 `setup/`。

第一次要下载 Oracle 镜像和依赖，会比较久。之后打开 http://localhost:4200 ，后端和数据库都显示“正常”就是跑通了。

必须先有一次提交，agent 才能创建 worktree。

## 让 agent 做第一个任务

```bash
claude --agent orchestrator
```

然后输入：`做 docs/tasks/001-create-ticket.md`

第一次打开时要信任这个目录，否则限制目录的 hook 不会运行。

## 路线

1. **V1**：backend + reviewer 完成任务 001
2. **V2**：六个 agent 一起做“评论”功能，前后端并行
3. **V3**：AI 自动分类、相似工单检索（Spring AI + Oracle 向量检索）
4. **V4**：用 Java 调 Claude API，自己写一个小 orchestrator

## 已知限制

目录限制只管 Edit 和 Write 工具，agent 仍可能用 Bash 命令改到别处，所以 reviewer 会再查一遍越界改动。
