# 001 创建工单（后端）

**派给：** backend，然后 reviewer。这一轮不派其他 agent。

## 要做什么

实现契约里的 `createTicket` 和 `getTicket`。`tickets` 表已由 `V1__create_tickets.sql` 建好。

## 验收标准

- [ ] `POST /api/tickets` 成功时返回 201、完整工单和 `Location` 头
- [ ] 不传 `priority` 时为 `MEDIUM`，新工单状态为 `OPEN`
- [ ] 标题或描述为空、只有空白、超长，或 `priority` 不合法时返回 400
- [ ] `GET /api/tickets/{id}` 返回工单；不存在时返回 404
- [ ] 错误响应的类型是 `application/problem+json`
- [ ] 以上每一条都有测试，`mvn verify` 通过
- [ ] 用 `docker compose up --build` 启动后，实际创建并查到一个工单

## 实现要求

- [ ] 分层为 controller → service → repository，controller 不直接调用 repository
- [ ] 使用 Lombok 减少样板代码，如构造器注入和日志
- [ ] repository 使用 Spring Data JDBC（如继承 `CrudRepository`），不手写 SQL；确实需要时才写，并注明原因

## 不做

列表、修改、删除、登录、前端页面。
