# 001 创建工单（后端）

**派给：** db（只做 V2 迁移），backend，然后 reviewer。这一轮不派其他 agent。

## 要做什么

实现契约里的 `createTicket` 和 `getTicket`。`tickets` 表已由 `V1__create_tickets.sql` 建好。

`description` 列受 4000 字节上限限制，存不下契约允许的 2000 个中文字符。新增 V2 迁移把它改为 CLOB，不修改 V1；长度上限由后端校验。

## 验收标准

- [ ] `POST /api/tickets` 成功时返回 201、完整工单和 `Location` 头
- [ ] 不传 `priority` 时为 `MEDIUM`，新工单状态为 `OPEN`
- [ ] 标题或描述为空、只有空白、超长，或 `priority` 不合法时返回 400
- [ ] 2000 个中文字符或 2000 个表情符号的描述能创建成功，查询时内容一致，并有连真实 Oracle 的测试
- [ ] V2 迁移保留已有工单的描述，`description` 仍为 NOT NULL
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
