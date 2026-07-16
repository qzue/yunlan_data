-- ============================================================
-- 05 DWS 日粒度汇总层
-- 设计约定：
--   1. 维度字段无值统一用 0 表示"全部/未指定"，不用 NULL 参与唯一键
--   2. 每张表按 (stat_date + 维度组合) 建唯一键，汇总任务可幂等重跑
--      （重跑 = 先删该日数据再重新生成，或 INSERT ... ON DUPLICATE KEY UPDATE）
--   3. 比率字段 DECIMAL(10,4)，除数为 0 时存 0
-- ============================================================
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `yunlan`;

-- ------------------------------------------------------------
-- 销售日汇总
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dws_sales_daily`;
CREATE TABLE `dws_sales_daily` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0全部',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称（冗余）',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0全部',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名（冗余）',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0全部',
  `channel_name` VARCHAR(64) DEFAULT NULL COMMENT '渠道名称（冗余）',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0全部',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称（冗余）',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `paid_order_count` INT NOT NULL DEFAULT 0 COMMENT '成交订单数（已支付+部分退款）',
  `sales_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '销售额（已支付订单pay_amount合计）',
  `pay_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '支付金额',
  `refund_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `actual_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `avg_order_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '客单价 = 实收金额/成交订单数',
  `refund_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '退款率 = 退款金额/支付金额',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `dept_id`, `sales_user_id`, `channel_id`, `product_id`),
  KEY `idx_date_deleted` (`stat_date`, `deleted`),
  KEY `idx_dept_date` (`dept_id`, `stat_date`, `deleted`),
  KEY `idx_user_date` (`sales_user_id`, `stat_date`, `deleted`),
  KEY `idx_channel_date` (`channel_id`, `stat_date`, `deleted`),
  KEY `idx_product_date` (`product_id`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='销售日汇总表';

-- ------------------------------------------------------------
-- 订单日汇总
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dws_order_daily`;
CREATE TABLE `dws_order_daily` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0全部',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0全部',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0全部',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0全部',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单总数',
  `paid_count` INT NOT NULL DEFAULT 0 COMMENT '已支付订单数',
  `unpaid_count` INT NOT NULL DEFAULT 0 COMMENT '待支付订单数',
  `cancel_count` INT NOT NULL DEFAULT 0 COMMENT '已取消订单数',
  `refund_count` INT NOT NULL DEFAULT 0 COMMENT '全额退款订单数',
  `partial_refund_count` INT NOT NULL DEFAULT 0 COMMENT '部分退款订单数',
  `order_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '订单金额',
  `pay_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '支付金额',
  `refund_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `actual_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `wechat_pay_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '微信支付金额',
  `alipay_pay_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '支付宝支付金额',
  `bank_pay_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '银行卡支付金额',
  `public_transfer_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '对公转账金额',
  `cash_pay_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '现金支付金额',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `dept_id`, `sales_user_id`, `channel_id`, `product_id`),
  KEY `idx_date_deleted` (`stat_date`, `deleted`),
  KEY `idx_dept_date` (`dept_id`, `stat_date`, `deleted`),
  KEY `idx_user_date` (`sales_user_id`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单日汇总表';

-- ------------------------------------------------------------
-- 线索日汇总
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dws_lead_daily`;
CREATE TABLE `dws_lead_daily` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0全部',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0全部',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0全部',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0全部',
  `lead_count` INT NOT NULL DEFAULT 0 COMMENT '新增线索数',
  `valid_lead_count` INT NOT NULL DEFAULT 0 COMMENT '有效线索数',
  `invalid_lead_count` INT NOT NULL DEFAULT 0 COMMENT '无效线索数',
  `duplicate_lead_count` INT NOT NULL DEFAULT 0 COMMENT '重复线索数',
  `converted_lead_count` INT NOT NULL DEFAULT 0 COMMENT '已转客户线索数',
  `high_intention_count` INT NOT NULL DEFAULT 0 COMMENT '高意向线索数',
  `middle_intention_count` INT NOT NULL DEFAULT 0 COMMENT '中意向线索数',
  `low_intention_count` INT NOT NULL DEFAULT 0 COMMENT '低意向线索数',
  `no_intention_count` INT NOT NULL DEFAULT 0 COMMENT '无意向线索数',
  `avg_first_contact_minutes` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '平均首次响应时长（分钟）',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `dept_id`, `sales_user_id`, `channel_id`, `product_id`),
  KEY `idx_date_deleted` (`stat_date`, `deleted`),
  KEY `idx_channel_date` (`channel_id`, `stat_date`, `deleted`),
  KEY `idx_dept_date` (`dept_id`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='线索日汇总表';

-- ------------------------------------------------------------
-- 客户日汇总
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dws_customer_daily`;
CREATE TABLE `dws_customer_daily` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0全部',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0全部',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0全部',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0全部',
  `customer_count` INT NOT NULL DEFAULT 0 COMMENT '客户总数（截至当日累计）',
  `new_customer_count` INT NOT NULL DEFAULT 0 COMMENT '新增客户数',
  `deal_customer_count` INT NOT NULL DEFAULT 0 COMMENT '成交客户数',
  `lost_customer_count` INT NOT NULL DEFAULT 0 COMMENT '流失客户数',
  `invalid_customer_count` INT NOT NULL DEFAULT 0 COMMENT '无效客户数',
  `repeat_customer_count` INT NOT NULL DEFAULT 0 COMMENT '复购客户数',
  `avg_follow_count` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '平均跟进次数',
  `avg_deal_cycle_days` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '平均成交周期（天）',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `dept_id`, `sales_user_id`, `channel_id`, `product_id`),
  KEY `idx_date_deleted` (`stat_date`, `deleted`),
  KEY `idx_dept_date` (`dept_id`, `stat_date`, `deleted`),
  KEY `idx_user_date` (`sales_user_id`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户日汇总表';

-- ------------------------------------------------------------
-- 渠道日汇总
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dws_channel_daily`;
CREATE TABLE `dws_channel_daily` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0全部',
  `channel_name` VARCHAR(64) DEFAULT NULL COMMENT '渠道名称（冗余）',
  `channel_type` TINYINT NOT NULL DEFAULT 0 COMMENT '渠道类型，0全部',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0全部',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0全部',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0全部',
  `impression_count` BIGINT NOT NULL DEFAULT 0 COMMENT '曝光量',
  `click_count` BIGINT NOT NULL DEFAULT 0 COMMENT '点击量',
  `form_count` INT NOT NULL DEFAULT 0 COMMENT '表单数',
  `lead_count` INT NOT NULL DEFAULT 0 COMMENT '线索数',
  `valid_lead_count` INT NOT NULL DEFAULT 0 COMMENT '有效线索数',
  `customer_count` INT NOT NULL DEFAULT 0 COMMENT '客户数',
  `deal_customer_count` INT NOT NULL DEFAULT 0 COMMENT '成交客户数',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `paid_order_count` INT NOT NULL DEFAULT 0 COMMENT '成交订单数',
  `sales_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '销售额',
  `actual_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `refund_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `cost_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '渠道成本',
  `lead_cost` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '线索成本 = 成本/线索数',
  `deal_cost` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '成交成本 = 成本/成交客户数',
  `roi` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT 'ROI = 实收金额/渠道成本',
  `click_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '点击率 = 点击/曝光',
  `form_convert_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '表单转化率 = 表单/点击',
  `lead_convert_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '线索转客户率',
  `customer_deal_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '客户成交率',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `channel_id`, `dept_id`, `sales_user_id`, `product_id`),
  KEY `idx_date_deleted` (`stat_date`, `deleted`),
  KEY `idx_channel_date` (`channel_id`, `stat_date`, `deleted`),
  KEY `idx_dept_date` (`dept_id`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='渠道日汇总表';

-- ------------------------------------------------------------
-- 课程产品日汇总
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dws_product_daily`;
CREATE TABLE `dws_product_daily` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0全部',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称（冗余）',
  `product_category` VARCHAR(64) DEFAULT NULL COMMENT '课程分类（冗余）',
  `subject_type` VARCHAR(64) DEFAULT NULL COMMENT '科目类型（冗余）',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0全部',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0全部',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0全部',
  `lead_count` INT NOT NULL DEFAULT 0 COMMENT '线索数',
  `customer_count` INT NOT NULL DEFAULT 0 COMMENT '客户数',
  `deal_customer_count` INT NOT NULL DEFAULT 0 COMMENT '成交客户数',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `paid_order_count` INT NOT NULL DEFAULT 0 COMMENT '成交订单数',
  `sales_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '销售额',
  `actual_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `refund_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `avg_order_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '客单价',
  `refund_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '退款率',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `product_id`, `dept_id`, `sales_user_id`, `channel_id`),
  KEY `idx_date_deleted` (`stat_date`, `deleted`),
  KEY `idx_product_date` (`product_id`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程产品日汇总表';

-- ------------------------------------------------------------
-- 团队日汇总（部门 + 销售人员粒度）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dws_team_daily`;
CREATE TABLE `dws_team_daily` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0全部',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称（冗余）',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0为部门汇总行',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名（冗余）',
  `lead_count` INT NOT NULL DEFAULT 0 COMMENT '线索数',
  `valid_lead_count` INT NOT NULL DEFAULT 0 COMMENT '有效线索数',
  `customer_count` INT NOT NULL DEFAULT 0 COMMENT '客户数',
  `deal_customer_count` INT NOT NULL DEFAULT 0 COMMENT '成交客户数',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `paid_order_count` INT NOT NULL DEFAULT 0 COMMENT '成交订单数',
  `sales_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '销售额',
  `actual_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `refund_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `avg_order_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '客单价',
  `lead_convert_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '线索转客户率',
  `customer_deal_rate` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '客户成交率',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `dept_id`, `sales_user_id`),
  KEY `idx_date_deleted` (`stat_date`, `deleted`),
  KEY `idx_dept_date` (`dept_id`, `stat_date`, `deleted`),
  KEY `idx_user_date` (`sales_user_id`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='团队日汇总表';

-- ------------------------------------------------------------
-- 地域日汇总
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dws_region_daily`;
CREATE TABLE `dws_region_daily` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `province` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '省份，空串表示全部',
  `city` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '城市，空串表示全部',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0全部',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0全部',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0全部',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0全部',
  `lead_count` INT NOT NULL DEFAULT 0 COMMENT '线索数',
  `customer_count` INT NOT NULL DEFAULT 0 COMMENT '客户数',
  `deal_customer_count` INT NOT NULL DEFAULT 0 COMMENT '成交客户数',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `sales_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '销售额',
  `actual_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `province`, `city`, `channel_id`, `product_id`, `dept_id`, `sales_user_id`),
  KEY `idx_date_deleted` (`stat_date`, `deleted`),
  KEY `idx_province_date` (`province`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='地域日汇总表';

-- ------------------------------------------------------------
-- 退款日汇总
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dws_refund_daily`;
CREATE TABLE `dws_refund_daily` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0全部',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0全部',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0全部',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0全部',
  `refund_reason_type` TINYINT NOT NULL DEFAULT 0 COMMENT '退款原因分类，0全部',
  `refund_order_count` INT NOT NULL DEFAULT 0 COMMENT '退款订单数',
  `full_refund_count` INT NOT NULL DEFAULT 0 COMMENT '全额退款订单数',
  `partial_refund_count` INT NOT NULL DEFAULT 0 COMMENT '部分退款订单数',
  `refund_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `avg_refund_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '平均退款金额',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `dept_id`, `sales_user_id`, `channel_id`, `product_id`, `refund_reason_type`),
  KEY `idx_date_deleted` (`stat_date`, `deleted`),
  KEY `idx_dept_date` (`dept_id`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='退款日汇总表';

-- ------------------------------------------------------------
-- 转化漏斗日汇总
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dws_funnel_daily`;
CREATE TABLE `dws_funnel_daily` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0全部',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0全部',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0全部',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0全部',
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
  UNIQUE KEY `uk_stat_dim` (`stat_date`, `dept_id`, `sales_user_id`, `channel_id`, `product_id`),
  KEY `idx_date_deleted` (`stat_date`, `deleted`),
  KEY `idx_channel_date` (`channel_id`, `stat_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='转化漏斗日汇总表';
