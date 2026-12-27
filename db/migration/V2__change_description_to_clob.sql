-- VARCHAR2 holds at most 4000 bytes, which cannot fit 2000 Chinese characters, so change it to CLOB.
-- The backend enforces the length limit.
-- Oracle cannot MODIFY a VARCHAR2 column directly to CLOB, so add a new column, copy the data,
-- drop the old column, and rename the new one.
--
-- Every DDL statement commits implicitly, so a failure partway through does not roll back the whole script.
-- To recover:
--   If description still exists: drop description_clob (if it was already created), run flyway repair,
--     then rerun the migration.
--   If description was already dropped: all the data is in description_clob. First run the final RENAME
--     statement manually, then run flyway repair and rerun the migration.
ALTER TABLE tickets ADD (description_clob CLOB);

UPDATE tickets SET description_clob = description;

-- If any row was not copied, the script fails here, before the old column is dropped.
ALTER TABLE tickets MODIFY (description_clob NOT NULL);

ALTER TABLE tickets DROP COLUMN description;

ALTER TABLE tickets RENAME COLUMN description_clob TO description;
