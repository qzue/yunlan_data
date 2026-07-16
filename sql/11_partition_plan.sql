-- ============================================================
-- 11 明细大表按月分区方案（预案脚本，默认不执行）
--
-- 启用条件：dwd_order_detail / dwd_lead_detail 单表超过 500 万行，
--           且大范围明细查询（导出/追溯）出现明显慢查询时启用。
--
-- MySQL 分区限制与本方案的处理：
--   1. 分区表的唯一索引必须包含分区列
--      -> 业务唯一键 uk_order_no / uk_lead_no 需改为 (order_no, 分区列) 组合唯一，
--         业务层判重逻辑不变（order_no 全局唯一由导入判重保证）。
--   2. 分区列不能为 NULL -> 使用 source_created_time（导入时必填）。
--   3. 已有大表 ALTER 加分区会重建表并锁表，务必在业务低峰 + 备份后执行；
--      超过 1000 万行建议用 pt-online-schema-change / gh-ost 在线变更。
--
-- 执行前必读：
--   a. 全量备份：mysqldump 或物理备份
--   b. 校验分区覆盖范围：MAXVALUE 兜底分区必须存在
--   c. 执行后用 EXPLAIN 验证分区裁剪（partitions 列）
-- ============================================================
USE `yunlan`;

-- ------------------------------------------------------------
-- 1. 订单明细分区（示例：2026 年按月 + MAXVALUE 兜底）
-- ------------------------------------------------------------
-- 第一步：调整唯一键以包含分区列
-- ALTER TABLE dwd_order_detail
--   DROP KEY uk_order_no,
--   ADD UNIQUE KEY uk_order_no_time (order_no, source_created_time);

-- 第二步：按月 RANGE 分区
-- ALTER TABLE dwd_order_detail
-- PARTITION BY RANGE COLUMNS (source_created_time) (
--   PARTITION p202601 VALUES LESS THAN ('2026-02-01'),
--   PARTITION p202602 VALUES LESS THAN ('2026-03-01'),
--   PARTITION p202603 VALUES LESS THAN ('2026-04-01'),
--   PARTITION p202604 VALUES LESS THAN ('2026-05-01'),
--   PARTITION p202605 VALUES LESS THAN ('2026-06-01'),
--   PARTITION p202606 VALUES LESS THAN ('2026-07-01'),
--   PARTITION p202607 VALUES LESS THAN ('2026-08-01'),
--   PARTITION p202608 VALUES LESS THAN ('2026-09-01'),
--   PARTITION p202609 VALUES LESS THAN ('2026-10-01'),
--   PARTITION p202610 VALUES LESS THAN ('2026-11-01'),
--   PARTITION p202611 VALUES LESS THAN ('2026-12-01'),
--   PARTITION p202612 VALUES LESS THAN ('2027-01-01'),
--   PARTITION pmax    VALUES LESS THAN (MAXVALUE)
-- );

-- ------------------------------------------------------------
-- 2. 线索明细分区（同上）
-- ------------------------------------------------------------
-- ALTER TABLE dwd_lead_detail
--   DROP KEY uk_lead_no,
--   ADD UNIQUE KEY uk_lead_no_time (lead_no, source_created_time);
--
-- ALTER TABLE dwd_lead_detail
-- PARTITION BY RANGE COLUMNS (source_created_time) (
--   PARTITION p202601 VALUES LESS THAN ('2026-02-01'),
--   -- ... 按月同上 ...
--   PARTITION pmax    VALUES LESS THAN (MAXVALUE)
-- );

-- ------------------------------------------------------------
-- 3. 滚动维护：每月初把下月分区从 pmax 中拆出
--    （由 DBA 定时执行或接入调度；REORGANIZE 只重建 pmax，代价小）
-- ------------------------------------------------------------
DROP PROCEDURE IF EXISTS add_next_month_partition;
DELIMITER $$
CREATE PROCEDURE add_next_month_partition(IN tbl VARCHAR(64))
BEGIN
  DECLARE next_month DATE;
  DECLARE part_name VARCHAR(16);
  DECLARE upper_bound VARCHAR(16);
  SET next_month = DATE_ADD(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 1 MONTH);
  SET part_name = CONCAT('p', DATE_FORMAT(next_month, '%Y%m'));
  SET upper_bound = DATE_FORMAT(DATE_ADD(next_month, INTERVAL 1 MONTH), '%Y-%m-01');
  SET @sql = CONCAT('ALTER TABLE ', tbl,
                    ' REORGANIZE PARTITION pmax INTO (',
                    ' PARTITION ', part_name, ' VALUES LESS THAN (''', upper_bound, '''),',
                    ' PARTITION pmax VALUES LESS THAN (MAXVALUE))');
  PREPARE stmt FROM @sql;
  EXECUTE stmt;
  DEALLOCATE PREPARE stmt;
END$$
DELIMITER ;

-- 使用示例（分区启用后每月执行）：
-- CALL add_next_month_partition('dwd_order_detail');
-- CALL add_next_month_partition('dwd_lead_detail');

-- ------------------------------------------------------------
-- 4. 验证分区裁剪
-- ------------------------------------------------------------
-- EXPLAIN SELECT COUNT(*) FROM dwd_order_detail
-- WHERE source_created_time >= '2026-07-01' AND source_created_time < '2026-08-01';
-- 预期 partitions 列只包含 p202607

-- ------------------------------------------------------------
-- 5. 替代方案：按月归档（数据量在 500 万 - 1000 万且历史数据极少查询时更简单）
--    每月把 N 个月前的明细 INSERT INTO 归档表后 DELETE，
--    归档表结构同源表（后缀 _archive），统计不受影响（走 DWS）。
-- ------------------------------------------------------------
