# 工单系统

用来练习多 agent 协作的项目。Angular → Spring Boot → Oracle，用 Docker Compose 运行。

## 目录

| 目录 | 内容 | 负责的 agent |
|---|---|---|
| `contracts/openapi.yaml` | 前后端接口契约 | orchestrator |
| `docs/tasks/` | 任务和验收标准 | orchestrator |
| `docs/design/` | 页面规格 | designer |
| `db/migration/` | Flyway 脚本 | db |
| `backend/` | Spring Boot API | backend |
| `frontend/` | Angular 页面 | frontend |

目录权限由 `.claude/hooks/guard_paths.py` 执行。

## 规则

- 先改契约，再改代码。
- 每个任务一个 `feature/` 分支，由用户合并到 main。
- 提交信息格式：`<目录>: <做了什么>`，如 `backend: 实现创建工单接口`。
- 不提交 `.env` 或任何密钥。
- 没跑过的测试不能说通过。

## 命令

- 全部启动：`docker compose up --build`
- 后端测试：`cd backend && mvn verify`
- 前端测试：`cd frontend && npm test -- --watch=false`
