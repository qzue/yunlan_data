-- ============================================================
-- 04 DWD 明细事实层
-- 统一状态枚举口径（补充设计，全系统唯一算法来源）：
--   order_status：1待支付，2已支付，3已取消，4已全额退款，5部分退款
--   pay_status  ：0未支付，1已支付，2部分退款，3已全额退款
--   pay_method  ：1微信，2支付宝，3银行卡，4对公转账，5现金，99其他
--   lead_status ：1待处理，2有效，3无效，4重复，5已转客户
--   customer_status：1潜在，2意向，3成交，4流失，5无效
--   customer_level ：1普通，2银牌，3金牌，4钻石
--   intention_level：HIGH高，MIDDLE中，LOW低，NONE无
--   refund_status：1处理中，2退款成功，3退款失败
--   payment_status：1成功，2失败，3处理中
-- 销售额口径：order_status IN (2,5) AND pay_status IN (1,2) AND deleted=0
-- ============================================================
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `yunlan`;

-- ------------------------------------------------------------
-- 线索明细（仅统计，不做线索流转）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dwd_lead_detail`;
CREATE TABLE `dwd_lead_detail` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `lead_no` VARCHAR(64) NOT NULL COMMENT '线索编号',
  `lead_name` VARCHAR(128) DEFAULT NULL COMMENT '线索姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号（完整，需权限查看）',
  `phone_mask` VARCHAR(20) DEFAULT NULL COMMENT '手机号脱敏，如138****5678',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0未知',
  `channel_name` VARCHAR(64) DEFAULT NULL COMMENT '渠道名称（冗余）',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '意向课程产品ID，0未知',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称（冗余）',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0未分配',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名（冗余）',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0未知',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称（冗余）',
  `province` VARCHAR(64) DEFAULT NULL COMMENT '省份',
  `city` VARCHAR(64) DEFAULT NULL COMMENT '城市',
  `lead_status` TINYINT NOT NULL DEFAULT 1 COMMENT '线索状态：1待处理，2有效，3无效，4重复，5已转客户',
  `intention_level` VARCHAR(16) DEFAULT NULL COMMENT '意向等级：HIGH/MIDDLE/LOW/NONE',
  `is_valid` TINYINT NOT NULL DEFAULT 0 COMMENT '是否有效线索：1是，0否',
  `is_duplicate` TINYINT NOT NULL DEFAULT 0 COMMENT '是否重复线索：1是，0否',
  `is_converted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已转客户：1是，0否',
  `first_contact_minutes` INT DEFAULT NULL COMMENT '首次响应时长（分钟）',
  `converted_time` DATETIME DEFAULT NULL COMMENT '转客户时间',
  `source_created_time` DATETIME DEFAULT NULL COMMENT '业务发生时间（线索产生时间，统计时间口径）',
  `ods_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '来源ODS记录ID（数据血缘追溯）',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_lead_no` (`lead_no`),
  KEY `idx_source_time_deleted` (`source_created_time`, `deleted`),
  KEY `idx_dept_time_deleted` (`dept_id`, `source_created_time`, `deleted`),
  KEY `idx_user_time_deleted` (`sales_user_id`, `source_created_time`, `deleted`),
  KEY `idx_channel_time_deleted` (`channel_id`, `source_created_time`, `deleted`),
  KEY `idx_product_time_deleted` (`product_id`, `source_created_time`, `deleted`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='线索明细事实表';

-- ------------------------------------------------------------
-- 客户明细（仅统计，不做客户跟进）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dwd_customer_detail`;
CREATE TABLE `dwd_customer_detail` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `customer_no` VARCHAR(64) NOT NULL COMMENT '客户编号',
  `customer_name` VARCHAR(128) DEFAULT NULL COMMENT '客户姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号（完整，需权限查看）',
  `phone_mask` VARCHAR(20) DEFAULT NULL COMMENT '手机号脱敏',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0未知',
  `channel_name` VARCHAR(64) DEFAULT NULL COMMENT '渠道名称（冗余）',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '意向课程产品ID，0未知',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称（冗余）',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0未分配',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名（冗余）',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0未知',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称（冗余）',
  `province` VARCHAR(64) DEFAULT NULL COMMENT '省份',
  `city` VARCHAR(64) DEFAULT NULL COMMENT '城市',
  `customer_status` TINYINT NOT NULL DEFAULT 1 COMMENT '客户状态：1潜在，2意向，3成交，4流失，5无效',
  `customer_level` TINYINT DEFAULT NULL COMMENT '客户等级：1普通，2银牌，3金牌，4钻石',
  `intention_level` VARCHAR(16) DEFAULT NULL COMMENT '意向等级：HIGH/MIDDLE/LOW/NONE',
  `is_deal` TINYINT NOT NULL DEFAULT 0 COMMENT '是否成交：1是，0否',
  `is_lost` TINYINT NOT NULL DEFAULT 0 COMMENT '是否流失：1是，0否',
  `first_contact_time` DATETIME DEFAULT NULL COMMENT '首次接触时间',
  `deal_time` DATETIME DEFAULT NULL COMMENT '首次成交时间',
  `lost_time` DATETIME DEFAULT NULL COMMENT '流失时间',
  `follow_count` INT NOT NULL DEFAULT 0 COMMENT '跟进次数（外部导入统计值，本系统不做跟进）',
  `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数',
  `total_order_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '累计订单金额',
  `total_paid_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '累计支付金额',
  `total_refund_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '累计退款金额',
  `source_created_time` DATETIME DEFAULT NULL COMMENT '业务发生时间（客户创建时间，统计时间口径）',
  `ods_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '来源ODS记录ID',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_customer_no` (`customer_no`),
  KEY `idx_source_time_deleted` (`source_created_time`, `deleted`),
  KEY `idx_deal_time_deleted` (`deal_time`, `deleted`),
  KEY `idx_dept_time_deleted` (`dept_id`, `source_created_time`, `deleted`),
  KEY `idx_user_time_deleted` (`sales_user_id`, `source_created_time`, `deleted`),
  KEY `idx_channel_time_deleted` (`channel_id`, `source_created_time`, `deleted`),
  KEY `idx_product_time_deleted` (`product_id`, `source_created_time`, `deleted`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户明细事实表';

-- ------------------------------------------------------------
-- 订单明细
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dwd_order_detail`;
CREATE TABLE `dwd_order_detail` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号',
  `customer_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '客户ID（dwd_customer_detail.id）',
  `customer_no` VARCHAR(64) DEFAULT NULL COMMENT '客户编号',
  `customer_name` VARCHAR(128) DEFAULT NULL COMMENT '客户姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号（完整，需权限查看）',
  `phone_mask` VARCHAR(20) DEFAULT NULL COMMENT '手机号脱敏',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0未知',
  `channel_name` VARCHAR(64) DEFAULT NULL COMMENT '渠道名称（冗余）',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0未知',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称（冗余）',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0未分配',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名（冗余）',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0未知',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称（冗余）',
  `province` VARCHAR(64) DEFAULT NULL COMMENT '省份',
  `city` VARCHAR(64) DEFAULT NULL COMMENT '城市',
  `order_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '订单金额',
  `discount_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
  `pay_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '支付金额',
  `refund_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `actual_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额 = pay_amount - refund_amount',
  `order_status` TINYINT NOT NULL DEFAULT 1 COMMENT '订单状态：1待支付，2已支付，3已取消，4已全额退款，5部分退款',
  `pay_status` TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态：0未支付，1已支付，2部分退款，3已全额退款',
  `pay_method` TINYINT DEFAULT NULL COMMENT '支付方式：1微信，2支付宝，3银行卡，4对公转账，5现金，99其他',
  `order_time` DATETIME DEFAULT NULL COMMENT '下单时间（订单分析时间口径）',
  `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间（销售分析时间口径）',
  `refund_time` DATETIME DEFAULT NULL COMMENT '最近退款时间',
  `source_created_time` DATETIME DEFAULT NULL COMMENT '业务发生时间',
  `ods_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '来源ODS记录ID',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_pay_time_deleted` (`pay_time`, `deleted`),
  KEY `idx_order_time_deleted` (`order_time`, `deleted`),
  KEY `idx_dept_pay_time_deleted` (`dept_id`, `pay_time`, `deleted`),
  KEY `idx_user_pay_time_deleted` (`sales_user_id`, `pay_time`, `deleted`),
  KEY `idx_channel_pay_time_deleted` (`channel_id`, `pay_time`, `deleted`),
  KEY `idx_product_pay_time_deleted` (`product_id`, `pay_time`, `deleted`),
  KEY `idx_customer_no` (`customer_no`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单明细事实表';

-- ------------------------------------------------------------
-- 支付明细
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dwd_payment_detail`;
CREATE TABLE `dwd_payment_detail` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `payment_no` VARCHAR(64) NOT NULL COMMENT '支付流水号',
  `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号',
  `customer_no` VARCHAR(64) DEFAULT NULL COMMENT '客户编号',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0未知',
  `channel_name` VARCHAR(64) DEFAULT NULL COMMENT '渠道名称（冗余）',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0未知',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称（冗余）',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0未分配',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名（冗余）',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0未知',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称（冗余）',
  `payment_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '支付金额',
  `payment_method` TINYINT DEFAULT NULL COMMENT '支付方式：1微信，2支付宝，3银行卡，4对公转账，5现金，99其他',
  `payment_status` TINYINT NOT NULL DEFAULT 1 COMMENT '支付状态：1成功，2失败，3处理中',
  `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `transaction_no` VARCHAR(128) DEFAULT NULL COMMENT '第三方交易号',
  `ods_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '来源ODS记录ID',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_no` (`payment_no`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_pay_time_deleted` (`payment_time`, `deleted`),
  KEY `idx_dept_time_deleted` (`dept_id`, `payment_time`, `deleted`),
  KEY `idx_user_time_deleted` (`sales_user_id`, `payment_time`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付明细事实表';

-- ------------------------------------------------------------
-- 退款明细
-- refund_reason_type（补充设计）：退款原因归类，便于"退款原因分布"统计，
-- 避免自由文本无法聚合：1价格因素，2课程质量，3服务态度，4个人原因，
-- 5重复购买，6误购，99其他
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dwd_refund_detail`;
CREATE TABLE `dwd_refund_detail` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `refund_no` VARCHAR(64) NOT NULL COMMENT '退款单号',
  `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号',
  `customer_no` VARCHAR(64) DEFAULT NULL COMMENT '客户编号',
  `channel_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '渠道ID，0未知',
  `channel_name` VARCHAR(64) DEFAULT NULL COMMENT '渠道名称（冗余）',
  `product_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '课程产品ID，0未知',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称（冗余）',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0未分配',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名（冗余）',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0未知',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称（冗余）',
  `refund_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `refund_type` TINYINT NOT NULL DEFAULT 1 COMMENT '退款类型：1部分退款，2全额退款',
  `refund_reason_type` TINYINT NOT NULL DEFAULT 99 COMMENT '退款原因分类：1价格因素，2课程质量，3服务态度，4个人原因，5重复购买，6误购，99其他',
  `refund_reason` VARCHAR(255) DEFAULT NULL COMMENT '退款原因描述',
  `refund_status` TINYINT NOT NULL DEFAULT 1 COMMENT '退款状态：1处理中，2退款成功，3退款失败',
  `refund_time` DATETIME DEFAULT NULL COMMENT '退款时间（退款分析时间口径）',
  `ods_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '来源ODS记录ID',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_refund_no` (`refund_no`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_refund_time_deleted` (`refund_time`, `deleted`),
  KEY `idx_dept_time_deleted` (`dept_id`, `refund_time`, `deleted`),
  KEY `idx_user_time_deleted` (`sales_user_id`, `refund_time`, `deleted`),
  KEY `idx_channel_time_deleted` (`channel_id`, `refund_time`, `deleted`),
  KEY `idx_product_time_deleted` (`product_id`, `refund_time`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='退款明细事实表';

-- ------------------------------------------------------------
-- 渠道成本明细（日粒度，按渠道+日期唯一）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dwd_channel_cost_detail`;
CREATE TABLE `dwd_channel_cost_detail` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `channel_id` BIGINT UNSIGNED NOT NULL COMMENT '渠道ID',
  `channel_name` VARCHAR(64) DEFAULT NULL COMMENT '渠道名称（冗余）',
  `cost_date` DATE NOT NULL COMMENT '成本日期（渠道成本时间口径）',
  `cost_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '成本金额',
  `impression_count` BIGINT NOT NULL DEFAULT 0 COMMENT '曝光量',
  `click_count` BIGINT NOT NULL DEFAULT 0 COMMENT '点击量',
  `form_count` INT NOT NULL DEFAULT 0 COMMENT '表单数',
  `leads_count` INT NOT NULL DEFAULT 0 COMMENT '渠道报告线索数',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `ods_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '来源ODS记录ID',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_channel_date` (`channel_id`, `cost_date`),
  KEY `idx_cost_date_deleted` (`cost_date`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='渠道成本明细事实表';
