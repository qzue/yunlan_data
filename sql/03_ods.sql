-- ============================================================
-- 03 ODS 原始数据层
-- 设计原则（补充设计）：
--   1. 所有业务字段保持 VARCHAR 原样落地，不做类型转换，转换在清洗阶段做
--   2. 每行记录 import_task_id + row_num，可精确追溯到导入文件的某一行
--   3. raw_json 保留整行原始数据，排查问题时无需找回原始 Excel
--   4. process_status 记录清洗状态，清洗失败可重试
-- ============================================================
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `yunlan`;

-- ------------------------------------------------------------
-- 线索原始数据
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ods_lead_raw`;
CREATE TABLE `ods_lead_raw` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `import_task_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '导入任务ID',
  `row_num` INT DEFAULT NULL COMMENT '文件行号',
  `source_type` TINYINT NOT NULL DEFAULT 1 COMMENT '来源：1Excel导入，2API同步，3手动录入',
  `lead_no` VARCHAR(64) DEFAULT NULL COMMENT '线索编号',
  `lead_name` VARCHAR(128) DEFAULT NULL COMMENT '线索姓名',
  `phone` VARCHAR(64) DEFAULT NULL COMMENT '手机号（原样）',
  `channel_name` VARCHAR(128) DEFAULT NULL COMMENT '渠道名称（原样）',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称（原样）',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名（原样）',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称（原样）',
  `province` VARCHAR(64) DEFAULT NULL COMMENT '省份（原样）',
  `city` VARCHAR(64) DEFAULT NULL COMMENT '城市（原样）',
  `lead_status` VARCHAR(32) DEFAULT NULL COMMENT '线索状态（原样）',
  `intention_level` VARCHAR(32) DEFAULT NULL COMMENT '意向等级（原样）',
  `is_valid` VARCHAR(16) DEFAULT NULL COMMENT '是否有效（原样）',
  `is_converted` VARCHAR(16) DEFAULT NULL COMMENT '是否已转客户（原样）',
  `first_contact_minutes` VARCHAR(32) DEFAULT NULL COMMENT '首次响应时长分钟（原样）',
  `source_created_time` VARCHAR(64) DEFAULT NULL COMMENT '业务发生时间（原样）',
  `converted_time` VARCHAR(64) DEFAULT NULL COMMENT '转化时间（原样）',
  `raw_json` JSON DEFAULT NULL COMMENT '整行原始数据JSON',
  `process_status` TINYINT NOT NULL DEFAULT 0 COMMENT '清洗状态：0待处理，1成功，2失败',
  `error_message` VARCHAR(500) DEFAULT NULL COMMENT '清洗失败原因',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_task_status` (`import_task_id`, `process_status`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='线索原始数据表';

-- ------------------------------------------------------------
-- 客户原始数据
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ods_customer_raw`;
CREATE TABLE `ods_customer_raw` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `import_task_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '导入任务ID',
  `row_num` INT DEFAULT NULL COMMENT '文件行号',
  `source_type` TINYINT NOT NULL DEFAULT 1 COMMENT '来源：1Excel导入，2API同步，3手动录入',
  `customer_no` VARCHAR(64) DEFAULT NULL COMMENT '客户编号',
  `customer_name` VARCHAR(128) DEFAULT NULL COMMENT '客户姓名',
  `phone` VARCHAR(64) DEFAULT NULL COMMENT '手机号（原样）',
  `channel_name` VARCHAR(128) DEFAULT NULL COMMENT '渠道名称（原样）',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称（原样）',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名（原样）',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称（原样）',
  `province` VARCHAR(64) DEFAULT NULL COMMENT '省份（原样）',
  `city` VARCHAR(64) DEFAULT NULL COMMENT '城市（原样）',
  `customer_status` VARCHAR(32) DEFAULT NULL COMMENT '客户状态（原样）',
  `customer_level` VARCHAR(32) DEFAULT NULL COMMENT '客户等级（原样）',
  `intention_level` VARCHAR(32) DEFAULT NULL COMMENT '意向等级（原样）',
  `is_deal` VARCHAR(16) DEFAULT NULL COMMENT '是否成交（原样）',
  `is_lost` VARCHAR(16) DEFAULT NULL COMMENT '是否流失（原样）',
  `first_contact_time` VARCHAR(64) DEFAULT NULL COMMENT '首次接触时间（原样）',
  `deal_time` VARCHAR(64) DEFAULT NULL COMMENT '成交时间（原样）',
  `lost_time` VARCHAR(64) DEFAULT NULL COMMENT '流失时间（原样）',
  `follow_count` VARCHAR(16) DEFAULT NULL COMMENT '跟进次数（原样，仅统计用）',
  `source_created_time` VARCHAR(64) DEFAULT NULL COMMENT '业务发生时间（原样）',
  `raw_json` JSON DEFAULT NULL COMMENT '整行原始数据JSON',
  `process_status` TINYINT NOT NULL DEFAULT 0 COMMENT '清洗状态：0待处理，1成功，2失败',
  `error_message` VARCHAR(500) DEFAULT NULL COMMENT '清洗失败原因',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_task_status` (`import_task_id`, `process_status`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户原始数据表';

-- ------------------------------------------------------------
-- 订单原始数据
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ods_order_raw`;
CREATE TABLE `ods_order_raw` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `import_task_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '导入任务ID',
  `row_num` INT DEFAULT NULL COMMENT '文件行号',
  `source_type` TINYINT NOT NULL DEFAULT 1 COMMENT '来源：1Excel导入，2API同步，3手动录入',
  `order_no` VARCHAR(64) DEFAULT NULL COMMENT '订单编号',
  `customer_no` VARCHAR(64) DEFAULT NULL COMMENT '客户编号',
  `customer_name` VARCHAR(128) DEFAULT NULL COMMENT '客户姓名',
  `phone` VARCHAR(64) DEFAULT NULL COMMENT '手机号（原样）',
  `channel_name` VARCHAR(128) DEFAULT NULL COMMENT '渠道名称（原样）',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称（原样）',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名（原样）',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称（原样）',
  `province` VARCHAR(64) DEFAULT NULL COMMENT '省份（原样）',
  `city` VARCHAR(64) DEFAULT NULL COMMENT '城市（原样）',
  `order_amount` VARCHAR(32) DEFAULT NULL COMMENT '订单金额（原样）',
  `discount_amount` VARCHAR(32) DEFAULT NULL COMMENT '优惠金额（原样）',
  `pay_amount` VARCHAR(32) DEFAULT NULL COMMENT '支付金额（原样）',
  `refund_amount` VARCHAR(32) DEFAULT NULL COMMENT '退款金额（原样）',
  `order_status` VARCHAR(32) DEFAULT NULL COMMENT '订单状态（原样）',
  `pay_status` VARCHAR(32) DEFAULT NULL COMMENT '支付状态（原样）',
  `pay_method` VARCHAR(32) DEFAULT NULL COMMENT '支付方式（原样）',
  `order_time` VARCHAR(64) DEFAULT NULL COMMENT '下单时间（原样）',
  `pay_time` VARCHAR(64) DEFAULT NULL COMMENT '支付时间（原样）',
  `refund_time` VARCHAR(64) DEFAULT NULL COMMENT '退款时间（原样）',
  `raw_json` JSON DEFAULT NULL COMMENT '整行原始数据JSON',
  `process_status` TINYINT NOT NULL DEFAULT 0 COMMENT '清洗状态：0待处理，1成功，2失败',
  `error_message` VARCHAR(500) DEFAULT NULL COMMENT '清洗失败原因',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_task_status` (`import_task_id`, `process_status`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单原始数据表';

-- ------------------------------------------------------------
-- 支付原始数据
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ods_payment_raw`;
CREATE TABLE `ods_payment_raw` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `import_task_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '导入任务ID',
  `row_num` INT DEFAULT NULL COMMENT '文件行号',
  `source_type` TINYINT NOT NULL DEFAULT 1 COMMENT '来源：1Excel导入，2API同步，3手动录入',
  `payment_no` VARCHAR(64) DEFAULT NULL COMMENT '支付流水号',
  `order_no` VARCHAR(64) DEFAULT NULL COMMENT '订单编号',
  `customer_no` VARCHAR(64) DEFAULT NULL COMMENT '客户编号',
  `payment_amount` VARCHAR(32) DEFAULT NULL COMMENT '支付金额（原样）',
  `payment_method` VARCHAR(32) DEFAULT NULL COMMENT '支付方式（原样）',
  `payment_status` VARCHAR(32) DEFAULT NULL COMMENT '支付状态（原样）',
  `payment_time` VARCHAR(64) DEFAULT NULL COMMENT '支付时间（原样）',
  `transaction_no` VARCHAR(128) DEFAULT NULL COMMENT '第三方交易号',
  `raw_json` JSON DEFAULT NULL COMMENT '整行原始数据JSON',
  `process_status` TINYINT NOT NULL DEFAULT 0 COMMENT '清洗状态：0待处理，1成功，2失败',
  `error_message` VARCHAR(500) DEFAULT NULL COMMENT '清洗失败原因',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_task_status` (`import_task_id`, `process_status`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付原始数据表';

-- ------------------------------------------------------------
-- 退款原始数据
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ods_refund_raw`;
CREATE TABLE `ods_refund_raw` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `import_task_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '导入任务ID',
  `row_num` INT DEFAULT NULL COMMENT '文件行号',
  `source_type` TINYINT NOT NULL DEFAULT 1 COMMENT '来源：1Excel导入，2API同步，3手动录入',
  `refund_no` VARCHAR(64) DEFAULT NULL COMMENT '退款单号',
  `order_no` VARCHAR(64) DEFAULT NULL COMMENT '订单编号',
  `customer_no` VARCHAR(64) DEFAULT NULL COMMENT '客户编号',
  `refund_amount` VARCHAR(32) DEFAULT NULL COMMENT '退款金额（原样）',
  `refund_reason` VARCHAR(255) DEFAULT NULL COMMENT '退款原因（原样）',
  `refund_status` VARCHAR(32) DEFAULT NULL COMMENT '退款状态（原样）',
  `refund_time` VARCHAR(64) DEFAULT NULL COMMENT '退款时间（原样）',
  `raw_json` JSON DEFAULT NULL COMMENT '整行原始数据JSON',
  `process_status` TINYINT NOT NULL DEFAULT 0 COMMENT '清洗状态：0待处理，1成功，2失败',
  `error_message` VARCHAR(500) DEFAULT NULL COMMENT '清洗失败原因',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_task_status` (`import_task_id`, `process_status`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='退款原始数据表';

-- ------------------------------------------------------------
-- 渠道成本原始数据
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ods_channel_cost_raw`;
CREATE TABLE `ods_channel_cost_raw` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `import_task_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '导入任务ID',
  `row_num` INT DEFAULT NULL COMMENT '文件行号',
  `source_type` TINYINT NOT NULL DEFAULT 1 COMMENT '来源：1Excel导入，2API同步，3手动录入',
  `channel_name` VARCHAR(128) DEFAULT NULL COMMENT '渠道名称（原样）',
  `cost_date` VARCHAR(64) DEFAULT NULL COMMENT '成本日期（原样）',
  `cost_amount` VARCHAR(32) DEFAULT NULL COMMENT '成本金额（原样）',
  `impression_count` VARCHAR(32) DEFAULT NULL COMMENT '曝光量（原样）',
  `click_count` VARCHAR(32) DEFAULT NULL COMMENT '点击量（原样）',
  `form_count` VARCHAR(32) DEFAULT NULL COMMENT '表单数（原样）',
  `leads_count` VARCHAR(32) DEFAULT NULL COMMENT '线索数（原样）',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `raw_json` JSON DEFAULT NULL COMMENT '整行原始数据JSON',
  `process_status` TINYINT NOT NULL DEFAULT 0 COMMENT '清洗状态：0待处理，1成功，2失败',
  `error_message` VARCHAR(500) DEFAULT NULL COMMENT '清洗失败原因',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_task_status` (`import_task_id`, `process_status`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='渠道成本原始数据表';

-- ------------------------------------------------------------
-- 课程产品原始数据
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `ods_product_raw`;
CREATE TABLE `ods_product_raw` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `import_task_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '导入任务ID',
  `row_num` INT DEFAULT NULL COMMENT '文件行号',
  `source_type` TINYINT NOT NULL DEFAULT 1 COMMENT '来源：1Excel导入，2API同步，3手动录入',
  `product_code` VARCHAR(64) DEFAULT NULL COMMENT '课程产品编码',
  `product_name` VARCHAR(128) DEFAULT NULL COMMENT '课程产品名称',
  `product_category` VARCHAR(64) DEFAULT NULL COMMENT '课程分类（原样）',
  `subject_type` VARCHAR(64) DEFAULT NULL COMMENT '科目类型（原样）',
  `course_level` VARCHAR(32) DEFAULT NULL COMMENT '课程级别（原样）',
  `original_price` VARCHAR(32) DEFAULT NULL COMMENT '原价（原样）',
  `sale_price` VARCHAR(32) DEFAULT NULL COMMENT '销售价（原样）',
  `valid_days` VARCHAR(16) DEFAULT NULL COMMENT '有效天数（原样）',
  `raw_json` JSON DEFAULT NULL COMMENT '整行原始数据JSON',
  `process_status` TINYINT NOT NULL DEFAULT 0 COMMENT '清洗状态：0待处理，1成功，2失败',
  `error_message` VARCHAR(500) DEFAULT NULL COMMENT '清洗失败原因',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_task_status` (`import_task_id`, `process_status`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程产品原始数据表';
