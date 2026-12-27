-- VARCHAR2 最多 4000 字节，存不下 2000 个中文字符，改为 CLOB；长度上限由后端校验。
-- Oracle 不能把 VARCHAR2 直接 MODIFY 成 CLOB，所以加新列、复制、删旧列、改名。
--
-- 每条 DDL 都会隐式提交，中途失败不会整体回滚。恢复方法：
--   description 还在：删除 description_clob（如果已存在），执行 flyway repair 后重跑。
--   description 已删：数据都在 description_clob，先手动执行最后一条改名，再 repair 并重跑。
ALTER TABLE tickets ADD (description_clob CLOB);

UPDATE tickets SET description_clob = description;

-- 有任何一行没复制到就会在这里失败，此时旧列还没删
ALTER TABLE tickets MODIFY (description_clob NOT NULL);

ALTER TABLE tickets DROP COLUMN description;

ALTER TABLE tickets RENAME COLUMN description_clob TO description;
