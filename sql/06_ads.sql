-- ============================================================
-- 06 ADS 应用层：面向看板 / 大屏 / 固定报表的最终聚合结果
-- 设计约定：
--   stat_period：DAY / WEEK / MONTH / QUARTER / YEAR
--   由 ADS 汇总任务从 DWS 层生成，支持高并发只读查询
-- ============================================================
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `yunlan`;

-- ------------------------------------------------------------
-- 经营概览应用汇总（经营总览页核心指标一行取全）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ads_dashboard_summary`;
CREATE TABLE `ads_dashboard_summary` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `stat_period` VARCHAR(16) NOT NULL DEFAULT 'DAY' COMMENT '统计周期：DAY/WEEK/MONTH/QUARTER/YEAR',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0全部',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0全部',
  `sales_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '销售额',
  `actual_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `refund_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `paid_order_count` INT NOT NULL DEFAULT 0 COMMENT '成交订单数',
  `lead_count` INT NOT NULL DEFAULT 0 COMMENT '新增线索数',
  `valid_lead_count` INT NOT NULL DEFAULT 0 COMMENT '有效线索数',
  `new_customer_count` INT NOT NULL DEFAULT 0 COMMENT '新增客户数',
  `deal_customer_count` INT NOT NULL DEFAULT 0 COMMENT '成交客户数',
  `customer_total_count` INT NOT NULL DEFAULT 0 COMMENT '客户总数（累计）',
  `avg_order_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '客单价',
  `refund_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '退款率',
  `lead_convert_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '线索转客户率',
  `customer_deal_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '客户成交率',
  `channel_cost_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '渠道投入金额',
  `lead_cost` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '线索成本',
  `deal_cost` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '成交成本',
  `roi` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT 'ROI',
  `target_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '销售目标金额',
  `target_completion_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '目标完成率',
  `yoy_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '销售额同比增长率',
  `mom_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '销售额环比增长率',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `stat_period`, `dept_id`, `sales_user_id`),
  KEY `idx_period_date` (`stat_period`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='经营概览应用汇总表';

-- ------------------------------------------------------------
-- 销售排行应用汇总
-- rank_type：AMOUNT销售额，ACTUAL实收，ORDER订单数，DEAL成交客户数
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ads_sales_rank`;
CREATE TABLE `ads_sales_rank` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期（周期起始日）',
  `stat_period` VARCHAR(16) NOT NULL DEFAULT 'DAY' COMMENT '统计周期：DAY/WEEK/MONTH/QUARTER/YEAR',
  `rank_type` VARCHAR(16) NOT NULL DEFAULT 'AMOUNT' COMMENT '排行类型：AMOUNT/ACTUAL/ORDER/DEAL',
  `rank_no` INT NOT NULL DEFAULT 0 COMMENT '排名',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名',
  `sales_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '销售额',
  `actual_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `refund_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `deal_customer_count` INT NOT NULL DEFAULT 0 COMMENT '成交客户数',
  `avg_order_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '客单价',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `stat_period`, `rank_type`, `dept_id`, `sales_user_id`),
  KEY `idx_period_type_rank` (`stat_period`, `stat_date`, `rank_type`, `rank_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='销售排行应用汇总表';

-- ------------------------------------------------------------
-- 渠道 ROI 应用汇总
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ads_channel_roi`;
CREATE TABLE `ads_channel_roi` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期（周期起始日）',
  `stat_period` VARCHAR(16) NOT NULL DEFAULT 'DAY' COMMENT '统计周期：DAY/WEEK/MONTH/QUARTER/YEAR',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID',
  `channel_name` VARCHAR(64) DEFAULT NULL COMMENT '渠道名称',
  `channel_type` TINYINT NOT NULL DEFAULT 0 COMMENT '渠道类型',
  `cost_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '渠道成本',
  `budget_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '预算金额',
  `budget_used_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '预算消耗率',
  `lead_count` INT NOT NULL DEFAULT 0 COMMENT '线索数',
  `valid_lead_count` INT NOT NULL DEFAULT 0 COMMENT '有效线索数',
  `customer_count` INT NOT NULL DEFAULT 0 COMMENT '客户数',
  `deal_customer_count` INT NOT NULL DEFAULT 0 COMMENT '成交客户数',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `sales_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '销售额',
  `actual_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `refund_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `lead_cost` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '线索成本',
  `customer_cost` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '客户成本',
  `deal_cost` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '成交成本',
  `roi` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT 'ROI',
  `rank_no` INT NOT NULL DEFAULT 0 COMMENT 'ROI排名',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `stat_period`, `channel_id`),
  KEY `idx_period_date` (`stat_period`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='渠道ROI应用汇总表';

-- ------------------------------------------------------------
-- 课程产品排行应用汇总
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ads_product_rank`;
CREATE TABLE `ads_product_rank` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期（周期起始日）',
  `stat_period` VARCHAR(16) NOT NULL DEFAULT 'DAY' COMMENT '统计周期：DAY/WEEK/MONTH/QUARTER/YEAR',
  `rank_type` VARCHAR(16) NOT NULL DEFAULT 'AMOUNT' COMMENT '排行类型：AMOUNT销售额/ORDER订单数/CUSTOMER客户数/REFUND退款额',
  `rank_no` INT NOT NULL DEFAULT 0 COMMENT '排名',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称',
  `product_category` VARCHAR(64) DEFAULT NULL COMMENT '课程分类',
  `sales_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '销售额',
  `actual_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `refund_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `deal_customer_count` INT NOT NULL DEFAULT 0 COMMENT '成交客户数',
  `avg_order_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '客单价',
  `refund_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '退款率',
  `contribution_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '课程贡献率 = 该课程销售额/总销售额',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `stat_period`, `rank_type`, `product_id`),
  KEY `idx_period_type_rank` (`stat_period`, `stat_date`, `rank_type`, `rank_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程产品排行应用汇总表';

-- ------------------------------------------------------------
-- 团队排行应用汇总（部门粒度）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ads_team_rank`;
CREATE TABLE `ads_team_rank` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期（周期起始日）',
  `stat_period` VARCHAR(16) NOT NULL DEFAULT 'DAY' COMMENT '统计周期：DAY/WEEK/MONTH/QUARTER/YEAR',
  `rank_no` INT NOT NULL DEFAULT 0 COMMENT '排名',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称',
  `member_count` INT NOT NULL DEFAULT 0 COMMENT '在职销售人数',
  `sales_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '销售额',
  `actual_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `refund_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `lead_count` INT NOT NULL DEFAULT 0 COMMENT '线索数',
  `deal_customer_count` INT NOT NULL DEFAULT 0 COMMENT '成交客户数',
  `per_capita_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '人均销售额',
  `target_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '目标金额',
  `target_completion_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '目标完成率',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `stat_period`, `dept_id`),
  KEY `idx_period_rank` (`stat_period`, `stat_date`, `rank_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='团队排行应用汇总表';

-- ------------------------------------------------------------
-- 漏斗应用汇总
-- dim_type：ALL总体 / CHANNEL渠道 / PRODUCT课程 / USER销售 / DEPT部门 / REGION地域
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ads_funnel_summary`;
CREATE TABLE `ads_funnel_summary` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期（周期起始日）',
  `stat_period` VARCHAR(16) NOT NULL DEFAULT 'DAY' COMMENT '统计周期：DAY/WEEK/MONTH/QUARTER/YEAR',
  `dim_type` VARCHAR(16) NOT NULL DEFAULT 'ALL' COMMENT '维度类型：ALL/CHANNEL/PRODUCT/USER/DEPT/REGION',
  `dim_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '维度ID（渠道/课程/销售/部门ID），0全部',
  `dim_name` VARCHAR(128) DEFAULT NULL COMMENT '维度名称',
  `impression_count` BIGINT NOT NULL DEFAULT 0 COMMENT '曝光量',
  `click_count` BIGINT NOT NULL DEFAULT 0 COMMENT '点击量',
  `form_count` INT NOT NULL DEFAULT 0 COMMENT '表单数',
  `lead_count` INT NOT NULL DEFAULT 0 COMMENT '线索数',
  `valid_lead_count` INT NOT NULL DEFAULT 0 COMMENT '有效线索数',
  `customer_count` INT NOT NULL DEFAULT 0 COMMENT '客户数',
  `deal_customer_count` INT NOT NULL DEFAULT 0 COMMENT '成交客户数',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `paid_order_count` INT NOT NULL DEFAULT 0 COMMENT '支付订单数',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `stat_period`, `dim_type`, `dim_id`),
  KEY `idx_period_date` (`stat_period`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='漏斗应用汇总表';

-- ------------------------------------------------------------
-- 大屏应用汇总（模块化 JSON 快照，大屏一次请求拉取整屏数据）
-- module_code：core_metrics核心指标 / sales_trend销售趋势 / channel_top渠道排行 /
--              product_top课程排行 / user_top销售排行 / region_map地域热力 / funnel漏斗
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ads_bigscreen_summary`;
CREATE TABLE `ads_bigscreen_summary` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `module_code` VARCHAR(64) NOT NULL COMMENT '大屏模块编码',
  `payload` JSON NOT NULL COMMENT '模块数据JSON快照',
  `refresh_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '快照刷新时间',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_date_module` (`stat_date`, `module_code`),
  KEY `idx_module` (`module_code`, `stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='大屏应用汇总表';
