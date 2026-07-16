-- ============================================================
-- 02 DIM 维度层：渠道 / 课程产品 / 销售 / 部门 / 地域 / 日期 / 指标
-- ============================================================
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `yunlan`;

-- ------------------------------------------------------------
-- 渠道维度
-- channel_type：1内容平台，2搜索投放，3私域渠道，4人工导入，
--               5转介绍，6线下活动，7电话渠道，8表单渠道，99其他
-- cost_type：1按投放成本，2按人力成本，3无成本，99其他
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dim_channel`;
CREATE TABLE `dim_channel` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `channel_code` VARCHAR(64) NOT NULL COMMENT '渠道编码',
  `channel_name` VARCHAR(64) NOT NULL COMMENT '渠道名称',
  `channel_type` TINYINT NOT NULL DEFAULT 99 COMMENT '渠道类型：1内容平台，2搜索投放，3私域渠道，4人工导入，5转介绍，6线下活动，7电话渠道，8表单渠道，99其他',
  `parent_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '父渠道ID，0为顶级',
  `platform_name` VARCHAR(64) DEFAULT NULL COMMENT '平台名称',
  `account_name` VARCHAR(64) DEFAULT NULL COMMENT '投放账号名称',
  `cost_type` TINYINT NOT NULL DEFAULT 3 COMMENT '成本类型：1按投放成本，2按人力成本，3无成本，99其他',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用（停用后历史数据仍可统计）',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_channel_code` (`channel_code`),
  KEY `idx_type_status` (`channel_type`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='渠道维度表';

-- ------------------------------------------------------------
-- 课程产品维度
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dim_product`;
CREATE TABLE `dim_product` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `product_code` VARCHAR(64) NOT NULL COMMENT '课程产品编码',
  `product_name` VARCHAR(128) NOT NULL COMMENT '课程产品名称',
  `product_category` VARCHAR(64) NOT NULL COMMENT '课程分类：消防工程师/公务员考试/建造师/教师资格/其他职业考试',
  `subject_type` VARCHAR(64) DEFAULT NULL COMMENT '科目类型',
  `course_level` VARCHAR(32) DEFAULT NULL COMMENT '课程级别：基础班/强化班/冲刺班/通关班/精品班/面试班',
  `original_price` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '原价',
  `sale_price` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '销售价',
  `valid_days` INT DEFAULT NULL COMMENT '课程有效天数',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1在售，0停售（停售后历史数据仍可统计）',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_code` (`product_code`),
  KEY `idx_category_status` (`product_category`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程产品维度表';

-- ------------------------------------------------------------
-- 销售人员维度（由 sys_user 同步生成，含入离职日期用于新老销售对比）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dim_sales_user`;
CREATE TABLE `dim_sales_user` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '系统用户ID',
  `real_name` VARCHAR(64) NOT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `dept_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '部门ID',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称',
  `position_name` VARCHAR(64) DEFAULT NULL COMMENT '岗位名称',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1在职，0离职（离职后历史数据仍可统计）',
  `entry_date` DATE DEFAULT NULL COMMENT '入职日期',
  `leave_date` DATE DEFAULT NULL COMMENT '离职日期',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_dept_status` (`dept_id`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='销售人员维度表';

-- ------------------------------------------------------------
-- 部门维度（由 sys_dept 同步生成）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dim_dept`;
CREATE TABLE `dim_dept` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dept_id` BIGINT UNSIGNED NOT NULL COMMENT '系统部门ID',
  `dept_name` VARCHAR(64) NOT NULL COMMENT '部门名称',
  `parent_dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '父部门ID',
  `ancestors` VARCHAR(255) NOT NULL DEFAULT '0' COMMENT '祖级路径',
  `level` INT NOT NULL DEFAULT 1 COMMENT '层级',
  `leader_user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '负责人用户ID',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dept_id` (`dept_id`),
  KEY `idx_parent` (`parent_dept_id`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='部门维度表';

-- ------------------------------------------------------------
-- 地域维度
-- region_level：1省级，2市级
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dim_region`;
CREATE TABLE `dim_region` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `province_code` VARCHAR(16) NOT NULL COMMENT '省份编码',
  `province_name` VARCHAR(64) NOT NULL COMMENT '省份名称',
  `city_code` VARCHAR(16) DEFAULT NULL COMMENT '城市编码（省级记录为NULL）',
  `city_name` VARCHAR(64) DEFAULT NULL COMMENT '城市名称（省级记录为NULL）',
  `region_level` TINYINT NOT NULL DEFAULT 1 COMMENT '级别：1省级，2市级',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_province_city` (`province_code`, `city_code`),
  KEY `idx_level` (`region_level`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='地域维度表';

-- ------------------------------------------------------------
-- 日期维度（预生成 2024-01-01 至 2030-12-31，支持周/季度/节假日口径）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dim_date`;
CREATE TABLE `dim_date` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `date_value` DATE NOT NULL COMMENT '日期',
  `year` SMALLINT NOT NULL COMMENT '年份',
  `quarter` TINYINT NOT NULL COMMENT '季度：1-4',
  `month` TINYINT NOT NULL COMMENT '月份：1-12',
  `week_of_year` TINYINT NOT NULL COMMENT '年内周数（ISO 8601）',
  `day_of_month` TINYINT NOT NULL COMMENT '月内第几天',
  `day_of_week` TINYINT NOT NULL COMMENT '星期几：1周一 - 7周日',
  `is_weekend` TINYINT NOT NULL DEFAULT 0 COMMENT '是否周末：1是，0否',
  `is_holiday` TINYINT NOT NULL DEFAULT 0 COMMENT '是否法定节假日：1是，0否（需人工维护）',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_date_value` (`date_value`),
  KEY `idx_year_month` (`year`, `month`),
  KEY `idx_year_week` (`year`, `week_of_year`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='日期维度表';

-- ------------------------------------------------------------
-- 指标字典
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dim_metric`;
CREATE TABLE `dim_metric` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `metric_code` VARCHAR(64) NOT NULL COMMENT '指标编码，如 sales_amount',
  `metric_name` VARCHAR(64) NOT NULL COMMENT '指标名称',
  `metric_category` VARCHAR(32) NOT NULL COMMENT '指标分类：SALES/ORDER/LEAD/CUSTOMER/CHANNEL/PRODUCT/TEAM/REGION/REFUND/ROI/TARGET',
  `metric_unit` VARCHAR(16) DEFAULT NULL COMMENT '单位：元/个/人/%/倍',
  `metric_desc` VARCHAR(500) DEFAULT NULL COMMENT '指标业务含义',
  `calculation_rule` VARCHAR(1000) DEFAULT NULL COMMENT '计算口径说明',
  `data_source` VARCHAR(128) DEFAULT NULL COMMENT '数据来源表',
  `decimal_places` TINYINT NOT NULL DEFAULT 2 COMMENT '展示小数位数',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_metric_code` (`metric_code`),
  KEY `idx_category` (`metric_category`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='指标字典表';

-- ------------------------------------------------------------
-- 看板指标配置表（补充设计：指标中心"看板指标配置"菜单对应表，
-- 支持不同看板动态渲染指标卡片，可按角色差异化展示）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dim_metric_dashboard_config`;
CREATE TABLE `dim_metric_dashboard_config` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dashboard_code` VARCHAR(64) NOT NULL COMMENT '看板编码：dashboard/realtime/sales/orders/leads/customers/channels/products/teams/regions/refunds/bigscreen',
  `metric_code` VARCHAR(64) NOT NULL COMMENT '指标编码',
  `role_code` VARCHAR(64) NOT NULL DEFAULT 'ALL' COMMENT '角色编码，ALL 表示全部角色',
  `show_compare` TINYINT NOT NULL DEFAULT 1 COMMENT '是否显示同比环比：1是，0否',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dashboard_metric_role` (`dashboard_code`, `metric_code`, `role_code`),
  KEY `idx_dashboard` (`dashboard_code`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='看板指标配置表';
