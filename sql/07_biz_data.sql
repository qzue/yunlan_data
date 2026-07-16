-- ============================================================
-- 07 业务配置与数据中心：目标 / 预算 / 报表 / 导入 / 导出 / 质量 / 任务
-- ============================================================
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `yunlan`;

-- ------------------------------------------------------------
-- 销售目标表（月度，dept_id + sales_user_id 组合；
-- sales_user_id=0 表示部门目标，dept_id=0 表示公司目标）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `analysis_sales_target`;
CREATE TABLE `analysis_sales_target` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `target_year` SMALLINT NOT NULL COMMENT '目标年份',
  `target_month` TINYINT NOT NULL COMMENT '目标月份：1-12',
  `dept_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID，0公司整体',
  `dept_name` VARCHAR(64) DEFAULT NULL COMMENT '部门名称（冗余）',
  `sales_user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '销售人员ID，0为部门/公司目标',
  `sales_user_name` VARCHAR(64) DEFAULT NULL COMMENT '销售人员姓名（冗余）',
  `target_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '目标销售额',
  `target_order_count` INT NOT NULL DEFAULT 0 COMMENT '目标订单数',
  `target_customer_count` INT NOT NULL DEFAULT 0 COMMENT '目标成交客户数',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_target_dim` (`target_year`, `target_month`, `dept_id`, `sales_user_id`),
  KEY `idx_year_month` (`target_year`, `target_month`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='销售目标表';

-- ------------------------------------------------------------
-- 渠道预算表（月度）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `analysis_channel_budget`;
CREATE TABLE `analysis_channel_budget` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `budget_year` SMALLINT NOT NULL COMMENT '预算年份',
  `budget_month` TINYINT NOT NULL COMMENT '预算月份：1-12',
  `channel_id` BIGINT UNSIGNED NOT NULL COMMENT '渠道ID',
  `channel_name` VARCHAR(64) DEFAULT NULL COMMENT '渠道名称（冗余）',
  `budget_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '预算金额',
  `expected_lead_count` INT NOT NULL DEFAULT 0 COMMENT '预期线索数',
  `expected_customer_count` INT NOT NULL DEFAULT 0 COMMENT '预期客户数',
  `expected_sales_amount` DECIMAL(16,2) NOT NULL DEFAULT 0.00 COMMENT '预期销售额',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_budget_dim` (`budget_year`, `budget_month`, `channel_id`),
  KEY `idx_year_month` (`budget_year`, `budget_month`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='渠道预算表';

-- ------------------------------------------------------------
-- 目标预警配置表（补充设计：菜单"目标预警"对应表。
-- 按目标完成进度/预算消耗进度触发预警，供预警列表和消息提醒使用）
-- alert_type：1目标进度滞后，2预算超速消耗，3ROI低于阈值，4退款率超阈值
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `analysis_target_alert`;
CREATE TABLE `analysis_target_alert` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `alert_type` TINYINT NOT NULL COMMENT '预警类型：1目标进度滞后，2预算超速消耗，3ROI低于阈值，4退款率超阈值',
  `alert_name` VARCHAR(128) NOT NULL COMMENT '预警名称',
  `target_scope` VARCHAR(16) NOT NULL DEFAULT 'DEPT' COMMENT '预警对象：COMPANY公司/DEPT部门/USER销售/CHANNEL渠道',
  `scope_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '对象ID，0全部',
  `threshold_value` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '阈值（比率）',
  `compare_type` TINYINT NOT NULL DEFAULT 1 COMMENT '比较方式：1低于阈值告警，2高于阈值告警',
  `alert_level` TINYINT NOT NULL DEFAULT 2 COMMENT '预警级别：1提示，2警告，3严重',
  `notify_user_ids` VARCHAR(500) DEFAULT NULL COMMENT '通知用户ID列表，逗号分隔',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_type_status` (`alert_type`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='目标预警配置表';

-- ------------------------------------------------------------
-- 预警记录表（补充设计：预警任务扫描产生的记录）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `analysis_alert_record`;
CREATE TABLE `analysis_alert_record` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `alert_id` BIGINT UNSIGNED NOT NULL COMMENT '预警配置ID',
  `alert_name` VARCHAR(128) DEFAULT NULL COMMENT '预警名称（冗余）',
  `alert_level` TINYINT NOT NULL DEFAULT 2 COMMENT '预警级别：1提示，2警告，3严重',
  `stat_date` DATE NOT NULL COMMENT '触发统计日期',
  `actual_value` DECIMAL(16,4) NOT NULL DEFAULT 0.0000 COMMENT '实际值',
  `threshold_value` DECIMAL(10,4) NOT NULL DEFAULT 0.0000 COMMENT '阈值',
  `alert_content` VARCHAR(1000) DEFAULT NULL COMMENT '预警内容',
  `read_status` TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态：0未读，1已读，2已忽略',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_alert_date` (`alert_id`, `stat_date`),
  KEY `idx_read_status` (`read_status`, `created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预警记录表';

-- ------------------------------------------------------------
-- 报表配置表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `analysis_report_config`;
CREATE TABLE `analysis_report_config` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `report_code` VARCHAR(64) NOT NULL COMMENT '报表编码',
  `report_name` VARCHAR(128) NOT NULL COMMENT '报表名称',
  `report_type` VARCHAR(32) NOT NULL COMMENT '报表类型：DAILY日报/WEEKLY周报/MONTHLY月报/CUSTOM自定义',
  `metric_codes` VARCHAR(2000) DEFAULT NULL COMMENT '指标编码列表，逗号分隔',
  `dimension_codes` VARCHAR(500) DEFAULT NULL COMMENT '维度编码列表，逗号分隔：date/dept/user/channel/product/region',
  `filter_config` JSON DEFAULT NULL COMMENT '筛选条件配置JSON',
  `sort_config` JSON DEFAULT NULL COMMENT '排序配置JSON',
  `is_system` TINYINT NOT NULL DEFAULT 0 COMMENT '是否系统内置：1是（不可删除），0否',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_report_code` (`report_code`),
  KEY `idx_type_status` (`report_type`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='报表配置表';

-- ------------------------------------------------------------
-- 报表生成任务表
-- status：0排队中，1生成中，2成功，3失败
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `analysis_report_task`;
CREATE TABLE `analysis_report_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_no` VARCHAR(64) NOT NULL COMMENT '任务编号',
  `report_id` BIGINT UNSIGNED NOT NULL COMMENT '报表配置ID',
  `report_name` VARCHAR(128) DEFAULT NULL COMMENT '报表名称（冗余）',
  `biz_date_start` DATE DEFAULT NULL COMMENT '报表数据开始日期',
  `biz_date_end` DATE DEFAULT NULL COMMENT '报表数据结束日期',
  `file_name` VARCHAR(255) DEFAULT NULL COMMENT '生成文件名',
  `file_url` VARCHAR(500) DEFAULT NULL COMMENT '文件下载地址',
  `file_type` VARCHAR(16) NOT NULL DEFAULT 'XLSX' COMMENT '文件类型：XLSX/PDF',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0排队中，1生成中，2成功，3失败',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
  `finish_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  `error_message` VARCHAR(1000) DEFAULT NULL COMMENT '失败原因',
  `download_count` INT NOT NULL DEFAULT 0 COMMENT '下载次数',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_report_status` (`report_id`, `status`, `deleted`),
  KEY `idx_created_by_time` (`created_by`, `created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='报表生成任务表';

-- ------------------------------------------------------------
-- 数据导入任务表
-- import_type：LEAD/CUSTOMER/ORDER/PAYMENT/REFUND/CHANNEL_COST/PRODUCT/SALES_TARGET/CHANNEL_BUDGET
-- status：0待处理，1处理中，2成功，3部分失败，4失败
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_import_task`;
CREATE TABLE `data_import_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_no` VARCHAR(64) NOT NULL COMMENT '任务编号',
  `import_type` VARCHAR(32) NOT NULL COMMENT '导入类型：LEAD/CUSTOMER/ORDER/PAYMENT/REFUND/CHANNEL_COST/PRODUCT/SALES_TARGET/CHANNEL_BUDGET',
  `file_name` VARCHAR(255) NOT NULL COMMENT '导入文件名',
  `file_url` VARCHAR(500) DEFAULT NULL COMMENT '文件存储地址',
  `total_count` INT NOT NULL DEFAULT 0 COMMENT '总行数',
  `success_count` INT NOT NULL DEFAULT 0 COMMENT '成功行数',
  `fail_count` INT NOT NULL DEFAULT 0 COMMENT '失败行数',
  `duplicate_count` INT NOT NULL DEFAULT 0 COMMENT '重复行数',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待处理，1处理中，2成功，3部分失败，4失败',
  `error_file_url` VARCHAR(500) DEFAULT NULL COMMENT '错误文件下载地址',
  `operator_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '操作人ID',
  `operator_name` VARCHAR(64) DEFAULT NULL COMMENT '操作人姓名',
  `started_time` DATETIME DEFAULT NULL COMMENT '开始处理时间',
  `finished_time` DATETIME DEFAULT NULL COMMENT '处理完成时间',
  `error_message` VARCHAR(1000) DEFAULT NULL COMMENT '整体失败原因',
  `summary_refreshed` TINYINT NOT NULL DEFAULT 0 COMMENT '汇总是否已刷新：0待刷新，1已刷新（导入后触发汇总重算标记）',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_type_status` (`import_type`, `status`, `deleted`),
  KEY `idx_operator_time` (`operator_id`, `created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据导入任务表';

-- ------------------------------------------------------------
-- 数据导入错误明细表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_import_error`;
CREATE TABLE `data_import_error` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '导入任务ID',
  `row_num` INT NOT NULL COMMENT '文件行号',
  `column_name` VARCHAR(64) DEFAULT NULL COMMENT '出错列名',
  `error_type` VARCHAR(32) DEFAULT NULL COMMENT '错误类型：REQUIRED必填/FORMAT格式/DUPLICATE重复/REF_MISSING维度缺失/RANGE数值范围',
  `error_message` VARCHAR(500) NOT NULL COMMENT '错误原因',
  `raw_data` JSON DEFAULT NULL COMMENT '该行原始数据JSON',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_task_row` (`task_id`, `row_num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据导入错误明细表';

-- ------------------------------------------------------------
-- 异步导出任务表（补充设计：导出超过 5 万行走异步任务，
-- 前端在"导出记录"页查看进度并下载）
-- status：0排队中，1导出中，2成功，3失败
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_export_task`;
CREATE TABLE `data_export_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_no` VARCHAR(64) NOT NULL COMMENT '任务编号',
  `export_type` VARCHAR(32) NOT NULL COMMENT '导出类型：SALES/ORDER/LEAD/CUSTOMER/CHANNEL/PRODUCT/TEAM/REGION/REFUND/REPORT',
  `export_name` VARCHAR(128) NOT NULL COMMENT '导出名称',
  `query_params` JSON DEFAULT NULL COMMENT '导出时的查询条件JSON（含数据权限快照）',
  `total_count` INT NOT NULL DEFAULT 0 COMMENT '导出总行数',
  `file_name` VARCHAR(255) DEFAULT NULL COMMENT '文件名',
  `file_url` VARCHAR(500) DEFAULT NULL COMMENT '文件下载地址',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0排队中，1导出中，2成功，3失败',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
  `finish_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  `error_message` VARCHAR(1000) DEFAULT NULL COMMENT '失败原因',
  `expire_time` DATETIME DEFAULT NULL COMMENT '文件过期时间（过期后清理任务删除文件）',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_type_status` (`export_type`, `status`, `deleted`),
  KEY `idx_created_by_time` (`created_by`, `created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='异步导出任务表';

-- ------------------------------------------------------------
-- 数据质量问题表
-- issue_level：1提示，2警告，3严重
-- fix_status：0未处理，1已修复，2已忽略
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_quality_issue`;
CREATE TABLE `data_quality_issue` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `issue_no` VARCHAR(64) NOT NULL COMMENT '问题编号',
  `issue_type` VARCHAR(64) NOT NULL COMMENT '问题类型：PHONE_EMPTY/PHONE_FORMAT/CHANNEL_MISSING/PRODUCT_MISSING/USER_MISSING/DEPT_MISSING/AMOUNT_NEGATIVE/REFUND_EXCEED/TIME_INVALID/DUPLICATE_ORDER/DUPLICATE_PHONE/INVALID_STATUS/DIM_MISSING',
  `issue_level` TINYINT NOT NULL DEFAULT 2 COMMENT '问题级别：1提示，2警告，3严重',
  `source_table` VARCHAR(64) NOT NULL COMMENT '来源表名',
  `source_id` BIGINT UNSIGNED NOT NULL COMMENT '来源记录ID',
  `field_name` VARCHAR(64) DEFAULT NULL COMMENT '问题字段',
  `issue_desc` VARCHAR(500) DEFAULT NULL COMMENT '问题描述',
  `check_date` DATE DEFAULT NULL COMMENT '检查日期',
  `fix_status` TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态：0未处理，1已修复，2已忽略',
  `fix_time` DATETIME DEFAULT NULL COMMENT '处理时间',
  `fix_user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '处理人ID',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_issue_no` (`issue_no`),
  UNIQUE KEY `uk_source_field_type` (`source_table`, `source_id`, `field_name`, `issue_type`),
  KEY `idx_type_status` (`issue_type`, `fix_status`, `deleted`),
  KEY `idx_check_date` (`check_date`, `issue_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据质量问题表';

-- ------------------------------------------------------------
-- 汇总/定时任务执行记录表
-- job_type：SALES_DAILY/ORDER_DAILY/LEAD_DAILY/CUSTOMER_DAILY/CHANNEL_DAILY/
--           PRODUCT_DAILY/TEAM_DAILY/REGION_DAILY/REFUND_DAILY/FUNNEL_DAILY/
--           ADS_REFRESH/REPORT_DAILY/CACHE_WARM/QUALITY_CHECK/DATA_CLEANUP
-- status：0运行中，1成功，2失败
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_job_log`;
CREATE TABLE `data_job_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `job_name` VARCHAR(128) NOT NULL COMMENT '任务名称',
  `job_type` VARCHAR(64) NOT NULL COMMENT '任务类型',
  `business_date` DATE DEFAULT NULL COMMENT '业务日期（汇总重跑的目标日期）',
  `trigger_type` TINYINT NOT NULL DEFAULT 1 COMMENT '触发方式：1定时调度，2手动触发，3导入触发',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0运行中，1成功，2失败',
  `success_count` INT NOT NULL DEFAULT 0 COMMENT '成功处理条数',
  `fail_count` INT NOT NULL DEFAULT 0 COMMENT '失败条数',
  `error_message` TEXT COMMENT '失败原因',
  `operator_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '手动触发人ID',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_type_date` (`job_type`, `business_date`),
  KEY `idx_status_time` (`status`, `start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='汇总任务执行记录表';

-- ------------------------------------------------------------
-- 数据清洗记录表（补充设计：菜单"数据清洗记录"对应表，
-- 记录 ODS -> DWD 每批清洗的转换结果）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_clean_log`;
CREATE TABLE `data_clean_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `import_task_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联导入任务ID',
  `source_table` VARCHAR(64) NOT NULL COMMENT '来源ODS表',
  `target_table` VARCHAR(64) NOT NULL COMMENT '目标DWD表',
  `total_count` INT NOT NULL DEFAULT 0 COMMENT '处理总数',
  `success_count` INT NOT NULL DEFAULT 0 COMMENT '清洗成功数',
  `fail_count` INT NOT NULL DEFAULT 0 COMMENT '清洗失败数',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0运行中，1成功，2失败',
  `error_message` TEXT COMMENT '失败原因',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_task` (`import_task_id`),
  KEY `idx_source_time` (`source_table`, `start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据清洗记录表';

-- ------------------------------------------------------------
-- 数据同步日志表（补充设计：菜单"数据同步日志"对应表，
-- 预留第三方系统 API / 数据库同步）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_sync_log`;
CREATE TABLE `data_sync_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `sync_source` VARCHAR(64) NOT NULL COMMENT '同步来源系统',
  `sync_type` VARCHAR(32) NOT NULL COMMENT '同步类型：API/DB',
  `data_type` VARCHAR(32) NOT NULL COMMENT '数据类型：LEAD/CUSTOMER/ORDER/PAYMENT/REFUND/CHANNEL_COST',
  `sync_count` INT NOT NULL DEFAULT 0 COMMENT '同步条数',
  `success_count` INT NOT NULL DEFAULT 0 COMMENT '成功条数',
  `fail_count` INT NOT NULL DEFAULT 0 COMMENT '失败条数',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0运行中，1成功，2失败',
  `error_message` TEXT COMMENT '失败原因',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  KEY `idx_source_time` (`sync_source`, `start_time`),
  KEY `idx_data_type` (`data_type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据同步日志表';
