-- ============================================================
-- 10 演示数据（可选执行）：演示账号 + 近 45 天订单/线索/客户/渠道成本 + DWS 汇总回填
-- 用确定性伪随机（基于序号取模）生成，重复执行前先清空相关表
-- ============================================================
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `yunlan`;
SET SESSION cte_max_recursion_depth = 5000;

-- ------------------------------------------------------------
-- 演示账号（仅 demo 配置执行，密码统一为 admin123）
-- ------------------------------------------------------------
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `dept_id`, `position_name`) VALUES
(1, 'admin',      '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 1, '系统管理员'),
(2, 'boss',       '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '王总',       1, '总经理'),
(3, 'manager1',   '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李主管',     2, '销售主管'),
(4, 'sales1',     '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张三',       3, '销售顾问'),
(5, 'sales2',     '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李四',       4, '销售顾问'),
(6, 'operation1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '赵运营',     5, '运营专员'),
(7, 'finance1',   '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '钱财务',     6, '财务专员'),
(8, 'analyst1',   '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '孙分析',     7, '数据分析师'),
(9, 'auditor1',   '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '周审计',     1, '审计专员');

INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1), (2, 2), (3, 3), (4, 4), (5, 4), (6, 5), (7, 6), (8, 7), (9, 8);

UPDATE `sys_dept` SET `leader_user_id` = 3 WHERE `id` = 2;

INSERT INTO `dim_sales_user` (`user_id`, `real_name`, `phone`, `dept_id`, `dept_name`, `position_name`, `entry_date`)
SELECT u.id, u.real_name, u.phone, u.dept_id, d.dept_name, u.position_name, '2025-01-01'
FROM `sys_user` u LEFT JOIN `sys_dept` d ON u.dept_id = d.id
WHERE u.deleted = 0 AND u.dept_id IN (2, 3, 4);

DELETE FROM dwd_order_detail;
DELETE FROM dwd_lead_detail;
DELETE FROM dwd_customer_detail;
DELETE FROM dwd_channel_cost_detail;
DELETE FROM dws_sales_daily;
DELETE FROM dws_order_daily;
DELETE FROM dws_lead_daily;
DELETE FROM dws_customer_daily;
DELETE FROM dws_funnel_daily;

-- ------------------------------------------------------------
-- 订单明细：600 单，销售 user 4(张三/一组=dept3) 与 5(李四/二组=dept4)
-- 90% 已支付(2)，5% 部分退款(5)，5% 已取消(3)
-- ------------------------------------------------------------
INSERT INTO dwd_order_detail
(order_no, customer_no, customer_name, phone, phone_mask, channel_id, channel_name,
 product_id, product_name, sales_user_id, sales_user_name, dept_id, dept_name,
 province, city, order_amount, discount_amount, pay_amount, refund_amount, actual_amount,
 order_status, pay_status, pay_method, order_time, pay_time, refund_time, source_created_time)
WITH RECURSIVE seq AS (
  SELECT 1 AS n UNION ALL SELECT n + 1 FROM seq WHERE n < 600
)
SELECT
  CONCAT('ORD', DATE_FORMAT(CURDATE(), '%Y%m'), LPAD(n, 6, '0')),
  CONCAT('CUS', LPAD(1 + (n MOD 400), 6, '0')),
  CONCAT('客户', 1 + (n MOD 400)),
  CONCAT('138', LPAD((n * 7919) MOD 100000000, 8, '0')),
  CONCAT('138****', LPAD((n * 7919) MOD 10000, 4, '0')),
  1 + (n MOD 3),
  ELT(1 + (n MOD 3), '抖音', '小红书', '百度搜索'),
  1 + (n MOD 7),
  (SELECT product_name FROM dim_product WHERE id = 1 + (n MOD 7)),
  IF(n MOD 2 = 0, 4, 5),
  IF(n MOD 2 = 0, '张三', '李四'),
  IF(n MOD 2 = 0, 3, 4),
  IF(n MOD 2 = 0, '销售一组', '销售二组'),
  ELT(1 + (n MOD 5), '广东省', '江苏省', '山东省', '河南省', '四川省'),
  ELT(1 + (n MOD 5), '深圳市', '南京市', '青岛市', '郑州市', '成都市'),
  (SELECT sale_price FROM dim_product WHERE id = 1 + (n MOD 7)),
  0.00,
  IF(n MOD 20 = 19, 0.00, (SELECT sale_price FROM dim_product WHERE id = 1 + (n MOD 7))),
  IF(n MOD 20 = 18, ROUND((SELECT sale_price FROM dim_product WHERE id = 1 + (n MOD 7)) * 0.3, 2), 0.00),
  IF(n MOD 20 = 19, 0.00,
     (SELECT sale_price FROM dim_product WHERE id = 1 + (n MOD 7))
       - IF(n MOD 20 = 18, ROUND((SELECT sale_price FROM dim_product WHERE id = 1 + (n MOD 7)) * 0.3, 2), 0.00)),
  CASE WHEN n MOD 20 = 19 THEN 3 WHEN n MOD 20 = 18 THEN 5 ELSE 2 END,
  CASE WHEN n MOD 20 = 19 THEN 0 WHEN n MOD 20 = 18 THEN 2 ELSE 1 END,
  1 + (n MOD 5),
  TIMESTAMP(CURDATE() - INTERVAL (n MOD 45) DAY, SEC_TO_TIME(28800 + (n * 97) MOD 43200)),
  IF(n MOD 20 = 19, NULL,
     TIMESTAMP(CURDATE() - INTERVAL (n MOD 45) DAY, SEC_TO_TIME(30600 + (n * 97) MOD 43200))),
  IF(n MOD 20 = 18,
     TIMESTAMP(CURDATE() - INTERVAL GREATEST((n MOD 45) - 2, 0) DAY, '15:00:00'), NULL),
  TIMESTAMP(CURDATE() - INTERVAL (n MOD 45) DAY, SEC_TO_TIME(28800 + (n * 97) MOD 43200))
FROM seq;

-- ------------------------------------------------------------
-- 线索明细：2000 条，渠道 1-6，80% 有效，25% 已转客户
-- ------------------------------------------------------------
INSERT INTO dwd_lead_detail
(lead_no, lead_name, phone, phone_mask, channel_id, channel_name, product_id, product_name,
 sales_user_id, sales_user_name, dept_id, dept_name, province, city,
 lead_status, intention_level, is_valid, is_duplicate, is_converted,
 first_contact_minutes, converted_time, source_created_time)
WITH RECURSIVE seq AS (
  SELECT 1 AS n UNION ALL SELECT n + 1 FROM seq WHERE n < 2000
)
SELECT
  CONCAT('LEAD', DATE_FORMAT(CURDATE(), '%Y%m'), LPAD(n, 6, '0')),
  CONCAT('线索', n),
  CONCAT('139', LPAD((n * 6131) MOD 100000000, 8, '0')),
  CONCAT('139****', LPAD((n * 6131) MOD 10000, 4, '0')),
  1 + (n MOD 6),
  (SELECT channel_name FROM dim_channel WHERE id = 1 + (n MOD 6)),
  1 + (n MOD 7),
  (SELECT product_name FROM dim_product WHERE id = 1 + (n MOD 7)),
  IF(n MOD 2 = 0, 4, 5),
  IF(n MOD 2 = 0, '张三', '李四'),
  IF(n MOD 2 = 0, 3, 4),
  IF(n MOD 2 = 0, '销售一组', '销售二组'),
  ELT(1 + (n MOD 5), '广东省', '江苏省', '山东省', '河南省', '四川省'),
  ELT(1 + (n MOD 5), '深圳市', '南京市', '青岛市', '郑州市', '成都市'),
  CASE WHEN n MOD 4 = 3 THEN 5 WHEN n MOD 10 = 9 THEN 3 WHEN n MOD 10 = 8 THEN 4 ELSE 2 END,
  ELT(1 + (n MOD 4), 'HIGH', 'MIDDLE', 'LOW', 'NONE'),
  IF(n MOD 10 IN (8, 9), 0, 1),
  IF(n MOD 10 = 8, 1, 0),
  IF(n MOD 4 = 3, 1, 0),
  5 + (n * 13) MOD 120,
  IF(n MOD 4 = 3, TIMESTAMP(CURDATE() - INTERVAL GREATEST((n MOD 45) - 1, 0) DAY, '14:00:00'), NULL),
  TIMESTAMP(CURDATE() - INTERVAL (n MOD 45) DAY, SEC_TO_TIME(28800 + (n * 61) MOD 43200))
FROM seq;

-- ------------------------------------------------------------
-- 客户明细：800 个，40% 成交
-- ------------------------------------------------------------
INSERT INTO dwd_customer_detail
(customer_no, customer_name, phone, phone_mask, channel_id, channel_name, product_id, product_name,
 sales_user_id, sales_user_name, dept_id, dept_name, province, city,
 customer_status, customer_level, intention_level, is_deal, is_lost,
 first_contact_time, deal_time, source_created_time)
WITH RECURSIVE seq AS (
  SELECT 1 AS n UNION ALL SELECT n + 1 FROM seq WHERE n < 800
)
SELECT
  CONCAT('CUS', LPAD(n, 6, '0')),
  CONCAT('客户', n),
  CONCAT('137', LPAD((n * 4409) MOD 100000000, 8, '0')),
  CONCAT('137****', LPAD((n * 4409) MOD 10000, 4, '0')),
  1 + (n MOD 6),
  (SELECT channel_name FROM dim_channel WHERE id = 1 + (n MOD 6)),
  1 + (n MOD 7),
  (SELECT product_name FROM dim_product WHERE id = 1 + (n MOD 7)),
  IF(n MOD 2 = 0, 4, 5),
  IF(n MOD 2 = 0, '张三', '李四'),
  IF(n MOD 2 = 0, 3, 4),
  IF(n MOD 2 = 0, '销售一组', '销售二组'),
  ELT(1 + (n MOD 5), '广东省', '江苏省', '山东省', '河南省', '四川省'),
  ELT(1 + (n MOD 5), '深圳市', '南京市', '青岛市', '郑州市', '成都市'),
  CASE WHEN n MOD 5 IN (0, 1) THEN 3 WHEN n MOD 10 = 7 THEN 4 ELSE 2 END,
  1 + (n MOD 4),
  ELT(1 + (n MOD 4), 'HIGH', 'MIDDLE', 'LOW', 'NONE'),
  IF(n MOD 5 IN (0, 1), 1, 0),
  IF(n MOD 10 = 7, 1, 0),
  TIMESTAMP(CURDATE() - INTERVAL (n MOD 45) DAY, '10:00:00'),
  IF(n MOD 5 IN (0, 1), TIMESTAMP(CURDATE() - INTERVAL GREATEST((n MOD 45) - 3, 0) DAY, '16:00:00'), NULL),
  TIMESTAMP(CURDATE() - INTERVAL (n MOD 45) DAY, SEC_TO_TIME(28800 + (n * 53) MOD 43200))
FROM seq;

-- ------------------------------------------------------------
-- 渠道成本：渠道 1-3 × 近 45 天
-- ------------------------------------------------------------
INSERT INTO dwd_channel_cost_detail
(channel_id, channel_name, cost_date, cost_amount, impression_count, click_count, form_count, leads_count)
WITH RECURSIVE seq AS (
  SELECT 0 AS n UNION ALL SELECT n + 1 FROM seq WHERE n < 44
)
SELECT c.id, c.channel_name, CURDATE() - INTERVAL s.n DAY,
       800 + ((s.n * 131 + c.id * 977) MOD 2200),
       50000 + ((s.n * 313 + c.id * 131) MOD 80000),
       2000 + ((s.n * 197 + c.id * 71) MOD 4000),
       80 + ((s.n * 89 + c.id * 37) MOD 120),
       40 + ((s.n * 53 + c.id * 29) MOD 60)
FROM seq s
JOIN dim_channel c ON c.id IN (1, 2, 3);

-- ------------------------------------------------------------
-- DWS 回填：销售日汇总（最细粒度行：日期×部门×销售×渠道×课程）
-- ------------------------------------------------------------
INSERT INTO dws_sales_daily
(stat_date, dept_id, dept_name, sales_user_id, sales_user_name, channel_id, channel_name,
 product_id, product_name, order_count, paid_order_count, sales_amount, pay_amount,
 refund_amount, actual_amount, avg_order_amount, refund_rate)
SELECT
  DATE(COALESCE(pay_time, order_time)),
  dept_id, MAX(dept_name), sales_user_id, MAX(sales_user_name),
  channel_id, MAX(channel_name), product_id, MAX(product_name),
  COUNT(*),
  SUM(order_status IN (2, 5)),
  SUM(IF(order_status IN (2, 5), pay_amount, 0)),
  SUM(pay_amount),
  SUM(refund_amount),
  SUM(actual_amount),
  IFNULL(SUM(actual_amount) / NULLIF(SUM(order_status IN (2, 5)), 0), 0),
  IFNULL(SUM(refund_amount) / NULLIF(SUM(pay_amount), 0), 0)
FROM dwd_order_detail
WHERE deleted = 0
GROUP BY DATE(COALESCE(pay_time, order_time)), dept_id, sales_user_id, channel_id, product_id;

-- ------------------------------------------------------------
-- DWS 回填：订单日汇总
-- ------------------------------------------------------------
INSERT INTO dws_order_daily
(stat_date, dept_id, sales_user_id, channel_id, product_id, order_count, paid_count,
 unpaid_count, cancel_count, refund_count, partial_refund_count, order_amount, pay_amount,
 refund_amount, actual_amount, wechat_pay_amount, alipay_pay_amount, bank_pay_amount,
 public_transfer_amount, cash_pay_amount)
SELECT
  DATE(COALESCE(pay_time, order_time)),
  dept_id, sales_user_id, channel_id, product_id,
  COUNT(*),
  SUM(order_status = 2), SUM(order_status = 1), SUM(order_status = 3),
  SUM(order_status = 4), SUM(order_status = 5),
  SUM(order_amount), SUM(pay_amount), SUM(refund_amount), SUM(actual_amount),
  SUM(IF(pay_method = 1, pay_amount, 0)), SUM(IF(pay_method = 2, pay_amount, 0)),
  SUM(IF(pay_method = 3, pay_amount, 0)), SUM(IF(pay_method = 4, pay_amount, 0)),
  SUM(IF(pay_method = 5, pay_amount, 0))
FROM dwd_order_detail
WHERE deleted = 0
GROUP BY DATE(COALESCE(pay_time, order_time)), dept_id, sales_user_id, channel_id, product_id;

-- ------------------------------------------------------------
-- DWS 回填：线索日汇总
-- ------------------------------------------------------------
INSERT INTO dws_lead_daily
(stat_date, dept_id, sales_user_id, channel_id, product_id, lead_count, valid_lead_count,
 invalid_lead_count, duplicate_lead_count, converted_lead_count, high_intention_count,
 middle_intention_count, low_intention_count, no_intention_count, avg_first_contact_minutes)
SELECT
  DATE(source_created_time), dept_id, sales_user_id, channel_id, product_id,
  COUNT(*), SUM(is_valid), SUM(lead_status = 3), SUM(is_duplicate), SUM(is_converted),
  SUM(intention_level = 'HIGH'), SUM(intention_level = 'MIDDLE'),
  SUM(intention_level = 'LOW'), SUM(intention_level = 'NONE'),
  IFNULL(AVG(first_contact_minutes), 0)
FROM dwd_lead_detail
WHERE deleted = 0
GROUP BY DATE(source_created_time), dept_id, sales_user_id, channel_id, product_id;

-- ------------------------------------------------------------
-- DWS 回填：客户日汇总
-- ------------------------------------------------------------
INSERT INTO dws_customer_daily
(stat_date, dept_id, sales_user_id, channel_id, product_id, customer_count,
 new_customer_count, deal_customer_count, lost_customer_count, invalid_customer_count)
SELECT
  DATE(source_created_time), dept_id, sales_user_id, channel_id, product_id,
  COUNT(*), COUNT(*), SUM(is_deal), SUM(is_lost), SUM(customer_status = 5)
FROM dwd_customer_detail
WHERE deleted = 0
GROUP BY DATE(source_created_time), dept_id, sales_user_id, channel_id, product_id;

-- ------------------------------------------------------------
-- DWS 回填：漏斗日汇总
-- 线索/客户/订单阶段：日期×部门×销售×渠道 粒度
-- 曝光/点击/表单：渠道粒度（dept=0,user=0），度量不重叠可安全 SUM
-- ------------------------------------------------------------
INSERT INTO dws_funnel_daily
(stat_date, dept_id, sales_user_id, channel_id, product_id,
 lead_count, valid_lead_count, customer_count, deal_customer_count, order_count, paid_order_count)
SELECT stat_date, dept_id, sales_user_id, channel_id, 0,
       SUM(lead_count), SUM(valid_lead_count), 0, 0, 0, 0
FROM dws_lead_daily GROUP BY stat_date, dept_id, sales_user_id, channel_id
ON DUPLICATE KEY UPDATE lead_count = VALUES(lead_count), valid_lead_count = VALUES(valid_lead_count);

INSERT INTO dws_funnel_daily
(stat_date, dept_id, sales_user_id, channel_id, product_id,
 lead_count, valid_lead_count, customer_count, deal_customer_count, order_count, paid_order_count)
SELECT stat_date, dept_id, sales_user_id, channel_id, 0,
       0, 0, SUM(new_customer_count), SUM(deal_customer_count), 0, 0
FROM dws_customer_daily GROUP BY stat_date, dept_id, sales_user_id, channel_id
ON DUPLICATE KEY UPDATE customer_count = VALUES(customer_count),
                        deal_customer_count = VALUES(deal_customer_count);

INSERT INTO dws_funnel_daily
(stat_date, dept_id, sales_user_id, channel_id, product_id,
 lead_count, valid_lead_count, customer_count, deal_customer_count, order_count, paid_order_count)
SELECT stat_date, dept_id, sales_user_id, channel_id, 0,
       0, 0, 0, 0, SUM(order_count), SUM(paid_order_count)
FROM dws_sales_daily GROUP BY stat_date, dept_id, sales_user_id, channel_id
ON DUPLICATE KEY UPDATE order_count = VALUES(order_count),
                        paid_order_count = VALUES(paid_order_count);

INSERT INTO dws_funnel_daily
(stat_date, dept_id, sales_user_id, channel_id, product_id, impression_count, click_count, form_count,
 lead_count, valid_lead_count, customer_count, deal_customer_count, order_count, paid_order_count)
SELECT cost_date, 0, 0, channel_id, 0, SUM(impression_count), SUM(click_count), SUM(form_count),
       0, 0, 0, 0, 0, 0
FROM dwd_channel_cost_detail WHERE deleted = 0
GROUP BY cost_date, channel_id
ON DUPLICATE KEY UPDATE impression_count = VALUES(impression_count),
                        click_count = VALUES(click_count), form_count = VALUES(form_count);

-- ------------------------------------------------------------
-- DWS 回填：地域日汇总（订单/线索/客户三源合并，度量互补）
-- ------------------------------------------------------------
INSERT INTO dws_region_daily
(stat_date, province, city, channel_id, product_id, dept_id, sales_user_id,
 lead_count, customer_count, deal_customer_count, order_count, sales_amount, actual_amount)
SELECT DATE(COALESCE(pay_time, order_time)), province, city, channel_id, product_id, dept_id, sales_user_id,
       0, 0, 0, COUNT(*), SUM(IF(order_status IN (2,5), pay_amount, 0)), SUM(actual_amount)
FROM dwd_order_detail WHERE deleted = 0 AND province IS NOT NULL
GROUP BY DATE(COALESCE(pay_time, order_time)), province, city, channel_id, product_id, dept_id, sales_user_id
ON DUPLICATE KEY UPDATE order_count = VALUES(order_count),
                        sales_amount = VALUES(sales_amount), actual_amount = VALUES(actual_amount);

INSERT INTO dws_region_daily
(stat_date, province, city, channel_id, product_id, dept_id, sales_user_id,
 lead_count, customer_count, deal_customer_count, order_count, sales_amount, actual_amount)
SELECT DATE(source_created_time), province, city, channel_id, product_id, dept_id, sales_user_id,
       COUNT(*), 0, 0, 0, 0, 0
FROM dwd_lead_detail WHERE deleted = 0 AND province IS NOT NULL
GROUP BY DATE(source_created_time), province, city, channel_id, product_id, dept_id, sales_user_id
ON DUPLICATE KEY UPDATE lead_count = VALUES(lead_count);

INSERT INTO dws_region_daily
(stat_date, province, city, channel_id, product_id, dept_id, sales_user_id,
 lead_count, customer_count, deal_customer_count, order_count, sales_amount, actual_amount)
SELECT DATE(source_created_time), province, city, channel_id, product_id, dept_id, sales_user_id,
       0, COUNT(*), SUM(is_deal), 0, 0, 0
FROM dwd_customer_detail WHERE deleted = 0 AND province IS NOT NULL
GROUP BY DATE(source_created_time), province, city, channel_id, product_id, dept_id, sales_user_id
ON DUPLICATE KEY UPDATE customer_count = VALUES(customer_count),
                        deal_customer_count = VALUES(deal_customer_count);
-- 退款明细：由部分退款订单生成
DELETE FROM dwd_refund_detail;
INSERT INTO dwd_refund_detail
(refund_no, order_no, customer_no, channel_id, channel_name, product_id, product_name,
 sales_user_id, sales_user_name, dept_id, dept_name, refund_amount, refund_type,
 refund_reason_type, refund_reason, refund_status, refund_time)
SELECT CONCAT('RF', order_no), order_no, customer_no, channel_id, channel_name, product_id, product_name,
       sales_user_id, sales_user_name, dept_id, dept_name, refund_amount, 1,
       1 + (id MOD 6), '演示退款原因', 2, refund_time
FROM dwd_order_detail WHERE deleted = 0 AND refund_amount > 0;

-- 渠道日汇总：订单/线索/客户/成本 四源合并
DELETE FROM dws_channel_daily;
INSERT INTO dws_channel_daily
(stat_date, channel_id, channel_name, channel_type, dept_id, sales_user_id, product_id,
 order_count, paid_order_count, sales_amount, actual_amount, refund_amount)
SELECT DATE(COALESCE(o.pay_time, o.order_time)), o.channel_id, MAX(o.channel_name), MAX(c.channel_type),
       o.dept_id, o.sales_user_id, o.product_id,
       COUNT(*), SUM(o.order_status IN (2,5)), SUM(IF(o.order_status IN (2,5), o.pay_amount, 0)),
       SUM(o.actual_amount), SUM(o.refund_amount)
FROM dwd_order_detail o LEFT JOIN dim_channel c ON o.channel_id = c.id
WHERE o.deleted = 0
GROUP BY DATE(COALESCE(o.pay_time, o.order_time)), o.channel_id, o.dept_id, o.sales_user_id, o.product_id;

INSERT INTO dws_channel_daily
(stat_date, channel_id, channel_name, channel_type, dept_id, sales_user_id, product_id, lead_count, valid_lead_count)
SELECT DATE(l.source_created_time), l.channel_id, MAX(l.channel_name), MAX(c.channel_type),
       l.dept_id, l.sales_user_id, l.product_id, COUNT(*), SUM(l.is_valid)
FROM dwd_lead_detail l LEFT JOIN dim_channel c ON l.channel_id = c.id
WHERE l.deleted = 0
GROUP BY DATE(l.source_created_time), l.channel_id, l.dept_id, l.sales_user_id, l.product_id
ON DUPLICATE KEY UPDATE lead_count = VALUES(lead_count), valid_lead_count = VALUES(valid_lead_count);

INSERT INTO dws_channel_daily
(stat_date, channel_id, channel_name, channel_type, dept_id, sales_user_id, product_id, customer_count, deal_customer_count)
SELECT DATE(cu.source_created_time), cu.channel_id, MAX(cu.channel_name), MAX(c.channel_type),
       cu.dept_id, cu.sales_user_id, cu.product_id, COUNT(*), SUM(cu.is_deal)
FROM dwd_customer_detail cu LEFT JOIN dim_channel c ON cu.channel_id = c.id
WHERE cu.deleted = 0
GROUP BY DATE(cu.source_created_time), cu.channel_id, cu.dept_id, cu.sales_user_id, cu.product_id
ON DUPLICATE KEY UPDATE customer_count = VALUES(customer_count), deal_customer_count = VALUES(deal_customer_count);

INSERT INTO dws_channel_daily
(stat_date, channel_id, channel_name, channel_type, dept_id, sales_user_id, product_id,
 impression_count, click_count, form_count, cost_amount)
SELECT cc.cost_date, cc.channel_id, MAX(cc.channel_name), MAX(c.channel_type), 0, 0, 0,
       SUM(cc.impression_count), SUM(cc.click_count), SUM(cc.form_count), SUM(cc.cost_amount)
FROM dwd_channel_cost_detail cc LEFT JOIN dim_channel c ON cc.channel_id = c.id
WHERE cc.deleted = 0
GROUP BY cc.cost_date, cc.channel_id
ON DUPLICATE KEY UPDATE impression_count = VALUES(impression_count), click_count = VALUES(click_count),
                        form_count = VALUES(form_count), cost_amount = VALUES(cost_amount);

-- 课程产品日汇总
DELETE FROM dws_product_daily;
INSERT INTO dws_product_daily
(stat_date, product_id, product_name, product_category, dept_id, sales_user_id, channel_id,
 order_count, paid_order_count, sales_amount, actual_amount, refund_amount)
SELECT DATE(COALESCE(o.pay_time, o.order_time)), o.product_id, MAX(o.product_name), MAX(p.product_category),
       o.dept_id, o.sales_user_id, o.channel_id,
       COUNT(*), SUM(o.order_status IN (2,5)), SUM(IF(o.order_status IN (2,5), o.pay_amount, 0)),
       SUM(o.actual_amount), SUM(o.refund_amount)
FROM dwd_order_detail o LEFT JOIN dim_product p ON o.product_id = p.id
WHERE o.deleted = 0
GROUP BY DATE(COALESCE(o.pay_time, o.order_time)), o.product_id, o.dept_id, o.sales_user_id, o.channel_id;

INSERT INTO dws_product_daily
(stat_date, product_id, product_name, product_category, dept_id, sales_user_id, channel_id, lead_count)
SELECT DATE(l.source_created_time), l.product_id, MAX(l.product_name), MAX(p.product_category),
       l.dept_id, l.sales_user_id, l.channel_id, COUNT(*)
FROM dwd_lead_detail l LEFT JOIN dim_product p ON l.product_id = p.id
WHERE l.deleted = 0
GROUP BY DATE(l.source_created_time), l.product_id, l.dept_id, l.sales_user_id, l.channel_id
ON DUPLICATE KEY UPDATE lead_count = VALUES(lead_count);

INSERT INTO dws_product_daily
(stat_date, product_id, product_name, product_category, dept_id, sales_user_id, channel_id, customer_count, deal_customer_count)
SELECT DATE(cu.source_created_time), cu.product_id, MAX(cu.product_name), MAX(p.product_category),
       cu.dept_id, cu.sales_user_id, cu.channel_id, COUNT(*), SUM(cu.is_deal)
FROM dwd_customer_detail cu LEFT JOIN dim_product p ON cu.product_id = p.id
WHERE cu.deleted = 0
GROUP BY DATE(cu.source_created_time), cu.product_id, cu.dept_id, cu.sales_user_id, cu.channel_id
ON DUPLICATE KEY UPDATE customer_count = VALUES(customer_count), deal_customer_count = VALUES(deal_customer_count);

-- 团队日汇总
DELETE FROM dws_team_daily;
INSERT INTO dws_team_daily
(stat_date, dept_id, dept_name, sales_user_id, sales_user_name,
 order_count, paid_order_count, sales_amount, actual_amount, refund_amount, avg_order_amount)
SELECT DATE(COALESCE(pay_time, order_time)), dept_id, MAX(dept_name), sales_user_id, MAX(sales_user_name),
       COUNT(*), SUM(order_status IN (2,5)), SUM(IF(order_status IN (2,5), pay_amount, 0)),
       SUM(actual_amount), SUM(refund_amount),
       IFNULL(SUM(actual_amount) / NULLIF(SUM(order_status IN (2,5)), 0), 0)
FROM dwd_order_detail WHERE deleted = 0
GROUP BY DATE(COALESCE(pay_time, order_time)), dept_id, sales_user_id;

INSERT INTO dws_team_daily
(stat_date, dept_id, dept_name, sales_user_id, sales_user_name, lead_count, valid_lead_count)
SELECT DATE(source_created_time), dept_id, MAX(dept_name), sales_user_id, MAX(sales_user_name),
       COUNT(*), SUM(is_valid)
FROM dwd_lead_detail WHERE deleted = 0
GROUP BY DATE(source_created_time), dept_id, sales_user_id
ON DUPLICATE KEY UPDATE lead_count = VALUES(lead_count), valid_lead_count = VALUES(valid_lead_count);

INSERT INTO dws_team_daily
(stat_date, dept_id, dept_name, sales_user_id, sales_user_name, customer_count, deal_customer_count)
SELECT DATE(source_created_time), dept_id, MAX(dept_name), sales_user_id, MAX(sales_user_name),
       COUNT(*), SUM(is_deal)
FROM dwd_customer_detail WHERE deleted = 0
GROUP BY DATE(source_created_time), dept_id, sales_user_id
ON DUPLICATE KEY UPDATE customer_count = VALUES(customer_count), deal_customer_count = VALUES(deal_customer_count);

-- 退款日汇总
DELETE FROM dws_refund_daily;
INSERT INTO dws_refund_daily
(stat_date, dept_id, sales_user_id, channel_id, product_id, refund_reason_type,
 refund_order_count, full_refund_count, partial_refund_count, refund_amount, avg_refund_amount)
SELECT DATE(refund_time), dept_id, sales_user_id, channel_id, product_id, refund_reason_type,
       COUNT(*), SUM(refund_type = 2), SUM(refund_type = 1), SUM(refund_amount),
       IFNULL(AVG(refund_amount), 0)
FROM dwd_refund_detail WHERE deleted = 0 AND refund_time IS NOT NULL
GROUP BY DATE(refund_time), dept_id, sales_user_id, channel_id, product_id, refund_reason_type;

-- 销售目标与渠道预算（当月演示）
DELETE FROM analysis_sales_target;
INSERT INTO analysis_sales_target
(target_year, target_month, dept_id, dept_name, sales_user_id, sales_user_name,
 target_amount, target_order_count, target_customer_count) VALUES
(YEAR(CURDATE()), MONTH(CURDATE()), 0, '公司整体', 0, NULL, 1500000.00, 350, 200),
(YEAR(CURDATE()), MONTH(CURDATE()), 2, '销售部', 0, NULL, 1500000.00, 350, 200),
(YEAR(CURDATE()), MONTH(CURDATE()), 3, '销售一组', 0, NULL, 800000.00, 180, 100),
(YEAR(CURDATE()), MONTH(CURDATE()), 4, '销售二组', 0, NULL, 700000.00, 170, 100),
(YEAR(CURDATE()), MONTH(CURDATE()), 3, '销售一组', 4, '张三', 800000.00, 180, 100),
(YEAR(CURDATE()), MONTH(CURDATE()), 4, '销售二组', 5, '李四', 700000.00, 170, 100);

DELETE FROM analysis_channel_budget;
INSERT INTO analysis_channel_budget
(budget_year, budget_month, channel_id, channel_name, budget_amount,
 expected_lead_count, expected_customer_count, expected_sales_amount) VALUES
(YEAR(CURDATE()), MONTH(CURDATE()), 1, '抖音', 60000.00, 500, 200, 600000.00),
(YEAR(CURDATE()), MONTH(CURDATE()), 2, '小红书', 55000.00, 450, 180, 550000.00),
(YEAR(CURDATE()), MONTH(CURDATE()), 3, '百度搜索', 65000.00, 480, 190, 620000.00);
