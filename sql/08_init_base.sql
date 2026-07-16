-- ============================================================
-- 08 生产基础数据：字典 / 角色 / 部门 / 渠道 / 课程 / 指标 / 地域 / 日期维度
-- 不创建任何登录账号；首个管理员由显式 bootstrap 配置创建，演示账号位于 10_demo_data.sql。
-- ============================================================
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `yunlan`;

-- ------------------------------------------------------------
-- 字典类型
-- ------------------------------------------------------------
INSERT INTO `sys_dict_type` (`dict_type`, `dict_name`, `remark`) VALUES
('order_status',     '订单状态',     '1待支付，2已支付，3已取消，4已全额退款，5部分退款'),
('pay_status',       '支付状态',     '0未支付，1已支付，2部分退款，3已全额退款'),
('pay_method',       '支付方式',     '1微信，2支付宝，3银行卡，4对公转账，5现金，99其他'),
('lead_status',      '线索状态',     '1待处理，2有效，3无效，4重复，5已转客户'),
('customer_status',  '客户状态',     '1潜在，2意向，3成交，4流失，5无效'),
('customer_level',   '客户等级',     '1普通，2银牌，3金牌，4钻石'),
('intention_level',  '意向等级',     'HIGH/MIDDLE/LOW/NONE'),
('channel_type',     '渠道类型',     '渠道分类'),
('refund_status',    '退款状态',     '1处理中，2退款成功，3退款失败'),
('refund_reason_type','退款原因分类','1价格因素，2课程质量，3服务态度，4个人原因，5重复购买，6误购，99其他'),
('cost_type',        '渠道成本类型', '1按投放成本，2按人力成本，3无成本，99其他'),
('import_type',      '导入类型',     'Excel导入业务类型'),
('data_scope',       '数据权限范围', '1全部，2本部门及下级，3本部门，4仅本人，5自定义'),
('time_granularity', '时间粒度',     'DAY/WEEK/MONTH/QUARTER/YEAR');

INSERT INTO `sys_dict_data` (`dict_type`, `dict_value`, `dict_label`, `sort_order`) VALUES
('order_status', '1', '待支付', 1), ('order_status', '2', '已支付', 2),
('order_status', '3', '已取消', 3), ('order_status', '4', '已全额退款', 4),
('order_status', '5', '部分退款', 5),
('pay_status', '0', '未支付', 1), ('pay_status', '1', '已支付', 2),
('pay_status', '2', '部分退款', 3), ('pay_status', '3', '已全额退款', 4),
('pay_method', '1', '微信', 1), ('pay_method', '2', '支付宝', 2),
('pay_method', '3', '银行卡', 3), ('pay_method', '4', '对公转账', 4),
('pay_method', '5', '现金', 5), ('pay_method', '99', '其他', 99),
('lead_status', '1', '待处理', 1), ('lead_status', '2', '有效', 2),
('lead_status', '3', '无效', 3), ('lead_status', '4', '重复', 4),
('lead_status', '5', '已转客户', 5),
('customer_status', '1', '潜在', 1), ('customer_status', '2', '意向', 2),
('customer_status', '3', '成交', 3), ('customer_status', '4', '流失', 4),
('customer_status', '5', '无效', 5),
('customer_level', '1', '普通', 1), ('customer_level', '2', '银牌', 2),
('customer_level', '3', '金牌', 3), ('customer_level', '4', '钻石', 4),
('intention_level', 'HIGH', '高意向', 1), ('intention_level', 'MIDDLE', '中意向', 2),
('intention_level', 'LOW', '低意向', 3), ('intention_level', 'NONE', '无意向', 4),
('channel_type', '1', '内容平台', 1), ('channel_type', '2', '搜索投放', 2),
('channel_type', '3', '私域渠道', 3), ('channel_type', '4', '人工导入', 4),
('channel_type', '5', '转介绍', 5), ('channel_type', '6', '线下活动', 6),
('channel_type', '7', '电话渠道', 7), ('channel_type', '8', '表单渠道', 8),
('channel_type', '99', '其他', 99),
('refund_status', '1', '处理中', 1), ('refund_status', '2', '退款成功', 2),
('refund_status', '3', '退款失败', 3),
('refund_reason_type', '1', '价格因素', 1), ('refund_reason_type', '2', '课程质量', 2),
('refund_reason_type', '3', '服务态度', 3), ('refund_reason_type', '4', '个人原因', 4),
('refund_reason_type', '5', '重复购买', 5), ('refund_reason_type', '6', '误购', 6),
('refund_reason_type', '99', '其他', 99),
('cost_type', '1', '按投放成本', 1), ('cost_type', '2', '按人力成本', 2),
('cost_type', '3', '无成本', 3), ('cost_type', '99', '其他', 99),
('import_type', 'LEAD', '线索数据导入', 1), ('import_type', 'CUSTOMER', '客户数据导入', 2),
('import_type', 'ORDER', '订单数据导入', 3), ('import_type', 'PAYMENT', '支付数据导入', 4),
('import_type', 'REFUND', '退款数据导入', 5), ('import_type', 'CHANNEL_COST', '渠道成本导入', 6),
('import_type', 'PRODUCT', '课程产品导入', 7), ('import_type', 'SALES_TARGET', '销售目标导入', 8),
('import_type', 'CHANNEL_BUDGET', '渠道预算导入', 9),
('data_scope', '1', '全部数据', 1), ('data_scope', '2', '本部门及下级部门数据', 2),
('data_scope', '3', '本部门数据', 3), ('data_scope', '4', '仅本人数据', 4),
('data_scope', '5', '自定义部门数据', 5),
('time_granularity', 'DAY', '日', 1), ('time_granularity', 'WEEK', '周', 2),
('time_granularity', 'MONTH', '月', 3), ('time_granularity', 'QUARTER', '季度', 4),
('time_granularity', 'YEAR', '年', 5);

-- ------------------------------------------------------------
-- 部门（总部 1 > 销售部 2 > 销售一组 3 / 销售二组 4；运营 5 财务 6 数分 7）
-- ------------------------------------------------------------
INSERT INTO `sys_dept` (`id`, `parent_id`, `dept_code`, `dept_name`, `ancestors`, `sort_order`) VALUES
(1, 0, 'HQ',      '总部',       '0',     1),
(2, 1, 'SALES',   '销售部',     '0,1',   2),
(3, 2, 'SALES_1', '销售一组',   '0,1,2', 3),
(4, 2, 'SALES_2', '销售二组',   '0,1,2', 4),
(5, 1, 'OPS',     '运营部',     '0,1',   5),
(6, 1, 'FIN',     '财务部',     '0,1',   6),
(7, 1, 'DATA',    '数据分析部', '0,1',   7);

-- ------------------------------------------------------------
-- 角色
-- ------------------------------------------------------------
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `role_type`, `data_scope`, `sort_order`, `remark`) VALUES
(1, 'ADMIN',         '系统管理员', 1, 1, 1, '全部数据权限'),
(2, 'BOSS',          '管理层',     1, 1, 2, '全部数据权限，看经营全局'),
(3, 'SALES_MANAGER', '销售主管',   1, 2, 3, '本部门及下级部门数据'),
(4, 'SALES',         '销售人员',   1, 4, 4, '仅本人数据'),
(5, 'OPERATION',     '运营人员',   1, 1, 5, '全部数据，敏感字段脱敏'),
(6, 'FINANCE',       '财务人员',   1, 1, 6, '全部数据，关注金额与退款'),
(7, 'DATA_ANALYST',  '数据分析师', 1, 1, 7, '全部数据，可维护指标'),
(8, 'AUDITOR',       '审计人员',   1, 1, 8, '全部数据只读，可查日志');

-- ------------------------------------------------------------
-- 部门维度同步
-- ------------------------------------------------------------
INSERT INTO `dim_dept` (`dept_id`, `dept_name`, `parent_dept_id`, `ancestors`, `level`, `leader_user_id`)
SELECT d.id, d.dept_name, d.parent_id, d.ancestors,
       (LENGTH(d.ancestors) - LENGTH(REPLACE(d.ancestors, ',', '')) + 1), d.leader_user_id
FROM `sys_dept` d WHERE d.deleted = 0;

-- ------------------------------------------------------------
-- 渠道
-- ------------------------------------------------------------
INSERT INTO `dim_channel` (`id`, `channel_code`, `channel_name`, `channel_type`, `platform_name`, `cost_type`, `sort_order`) VALUES
(1,  'DOUYIN',    '抖音',         1, '抖音',   1, 1),
(2,  'XHS',       '小红书',       1, '小红书', 1, 2),
(3,  'BAIDU',     '百度搜索',     2, '百度',   1, 3),
(4,  'EXCEL',     'Excel导入',    4, NULL,     3, 4),
(5,  'PHONE',     '电话咨询',     7, NULL,     2, 5),
(6,  'FORM',      '表单留资',     8, NULL,     1, 6),
(7,  'REFERRAL',  '老客户转介绍', 5, NULL,     3, 7),
(8,  'WECOM',     '企微私域',     3, '企业微信', 2, 8),
(9,  'MOMENTS',   '朋友圈',       3, '微信',   2, 9),
(10, 'OFFLINE',   '线下活动',     6, NULL,     1, 10),
(11, 'OTHER',     '其他',         99, NULL,    99, 99);

-- ------------------------------------------------------------
-- 课程产品
-- ------------------------------------------------------------
INSERT INTO `dim_product` (`id`, `product_code`, `product_name`, `product_category`, `course_level`, `original_price`, `sale_price`, `valid_days`, `sort_order`) VALUES
(1, 'FIRE_BASE',   '消防工程师基础班', '消防工程师', '基础班', 3980.00, 2980.00, 365, 1),
(2, 'FIRE_ADV',    '消防工程师强化班', '消防工程师', '强化班', 5980.00, 4980.00, 365, 2),
(3, 'FIRE_SPRINT', '消防工程师冲刺班', '消防工程师', '冲刺班', 8980.00, 6980.00, 180, 3),
(4, 'GWY_BASE',    '公务员考试基础班', '公务员考试', '基础班', 4980.00, 3980.00, 365, 4),
(5, 'GWY_INTV',    '公务员考试面试班', '公务员考试', '面试班', 6980.00, 5980.00, 180, 5),
(6, 'JZS_PASS',    '建造师通关班',     '建造师',     '通关班', 7980.00, 5980.00, 365, 6),
(7, 'JSZG_FINE',   '教师资格精品班',   '教师资格',   '精品班', 2980.00, 1980.00, 365, 7);

-- ------------------------------------------------------------
-- 指标字典
-- ------------------------------------------------------------
INSERT INTO `dim_metric` (`metric_code`, `metric_name`, `metric_category`, `metric_unit`, `metric_desc`, `calculation_rule`, `data_source`, `sort_order`) VALUES
('sales_amount',        '销售额',       'SALES',    '元', '已支付订单支付金额合计', 'SUM(pay_amount) WHERE order_status IN (2,5) AND pay_status IN (1,2) AND deleted=0', 'dws_sales_daily', 1),
('actual_amount',       '实收金额',     'SALES',    '元', '支付金额减去退款金额', 'SUM(pay_amount - refund_amount)', 'dws_sales_daily', 2),
('refund_amount',       '退款金额',     'REFUND',   '元', '退款金额合计', 'SUM(refund_amount)', 'dws_refund_daily', 3),
('order_count',         '订单数',       'ORDER',    '个', '订单总数', 'COUNT(order)', 'dws_order_daily', 4),
('paid_order_count',    '成交订单数',   'ORDER',    '个', '已支付订单数+部分退款订单数', 'COUNT WHERE order_status IN (2,5)', 'dws_order_daily', 5),
('lead_count',          '线索数',       'LEAD',     '个', '新增线索数量', 'COUNT(lead)', 'dws_lead_daily', 6),
('valid_lead_count',    '有效线索数',   'LEAD',     '个', '有效线索数量', 'COUNT WHERE is_valid=1', 'dws_lead_daily', 7),
('customer_count',      '客户数',       'CUSTOMER', '人', '客户数量', 'COUNT(customer)', 'dws_customer_daily', 8),
('new_customer_count',  '新增客户数',   'CUSTOMER', '人', '新增客户数量', 'COUNT WHERE source_created_time IN 周期', 'dws_customer_daily', 9),
('deal_customer_count', '成交客户数',   'CUSTOMER', '人', '成交客户数量', 'COUNT WHERE is_deal=1', 'dws_customer_daily', 10),
('avg_order_amount',    '客单价',       'SALES',    '元', '平均成交订单金额', '实收金额/成交订单数，除数为0返回0', 'dws_sales_daily', 11),
('refund_rate',         '退款率',       'REFUND',   '%',  '退款占支付比例', '退款金额/支付金额，除数为0返回0', 'dws_sales_daily', 12),
('lead_convert_rate',   '线索转客户率', 'LEAD',     '%',  '线索转化为客户的比例', '已转客户线索数/有效线索数，除数为0返回0', 'dws_lead_daily', 13),
('customer_deal_rate',  '客户成交率',   'CUSTOMER', '%',  '客户成交比例', '成交客户数/新增客户数，除数为0返回0', 'dws_customer_daily', 14),
('roi',                 'ROI',          'ROI',      '倍', '投入产出比', '实收金额/渠道成本，除数为0返回0', 'dws_channel_daily', 15),
('lead_cost',           '线索成本',     'ROI',      '元', '获取单条线索的成本', '渠道成本/新增线索数，除数为0返回0', 'dws_channel_daily', 16),
('deal_cost',           '成交成本',     'ROI',      '元', '获取单个成交客户的成本', '渠道成本/成交客户数，除数为0返回0', 'dws_channel_daily', 17),
('channel_cost_amount', '渠道投入金额', 'CHANNEL',  '元', '渠道成本合计', 'SUM(cost_amount)', 'dwd_channel_cost_detail', 18),
('target_completion_rate', '目标完成率','TARGET',   '%',  '销售目标完成比例', '实际销售额/目标销售额，除数为0返回0', 'analysis_sales_target', 19),
('lead_valid_rate',     '线索有效率',   'LEAD',     '%',  '有效线索占比', '有效线索数/线索总数，除数为0返回0', 'dws_lead_daily', 20),
('customer_lost_rate',  '客户流失率',   'CUSTOMER', '%',  '流失客户占比', '流失客户数/客户总数，除数为0返回0', 'dws_customer_daily', 21),
('customer_repeat_rate','客户复购率',   'CUSTOMER', '%',  '复购客户占比', '复购客户数/成交客户数，除数为0返回0', 'dws_customer_daily', 22),
('per_capita_amount',   '人均销售额',   'TEAM',     '元', '团队人均销售额', '销售额/在职销售人数，除数为0返回0', 'dws_team_daily', 23);

-- ------------------------------------------------------------
-- 地域维度（34 个省级行政区；市级数据可后续按需导入）
-- ------------------------------------------------------------
INSERT INTO `dim_region` (`province_code`, `province_name`, `region_level`, `sort_order`) VALUES
('110000', '北京市', 1, 1),  ('120000', '天津市', 1, 2),  ('130000', '河北省', 1, 3),
('140000', '山西省', 1, 4),  ('150000', '内蒙古自治区', 1, 5), ('210000', '辽宁省', 1, 6),
('220000', '吉林省', 1, 7),  ('230000', '黑龙江省', 1, 8), ('310000', '上海市', 1, 9),
('320000', '江苏省', 1, 10), ('330000', '浙江省', 1, 11), ('340000', '安徽省', 1, 12),
('350000', '福建省', 1, 13), ('360000', '江西省', 1, 14), ('370000', '山东省', 1, 15),
('410000', '河南省', 1, 16), ('420000', '湖北省', 1, 17), ('430000', '湖南省', 1, 18),
('440000', '广东省', 1, 19), ('450000', '广西壮族自治区', 1, 20), ('460000', '海南省', 1, 21),
('500000', '重庆市', 1, 22), ('510000', '四川省', 1, 23), ('520000', '贵州省', 1, 24),
('530000', '云南省', 1, 25), ('540000', '西藏自治区', 1, 26), ('610000', '陕西省', 1, 27),
('620000', '甘肃省', 1, 28), ('630000', '青海省', 1, 29), ('640000', '宁夏回族自治区', 1, 30),
('650000', '新疆维吾尔自治区', 1, 31), ('710000', '台湾省', 1, 32),
('810000', '香港特别行政区', 1, 33), ('820000', '澳门特别行政区', 1, 34);

-- ------------------------------------------------------------
-- 日期维度：预生成 2024-01-01 至 2030-12-31
-- ------------------------------------------------------------
SET SESSION cte_max_recursion_depth = 5000;
INSERT INTO `dim_date` (`date_value`, `year`, `quarter`, `month`, `week_of_year`, `day_of_month`, `day_of_week`, `is_weekend`)
WITH RECURSIVE date_seq AS (
  SELECT DATE('2024-01-01') AS d
  UNION ALL
  SELECT d + INTERVAL 1 DAY FROM date_seq WHERE d < '2030-12-31'
)
SELECT d, YEAR(d), QUARTER(d), MONTH(d), WEEK(d, 3), DAYOFMONTH(d), WEEKDAY(d) + 1,
       IF(WEEKDAY(d) >= 5, 1, 0)
FROM date_seq;

-- ------------------------------------------------------------
-- 看板指标配置（经营总览默认指标卡片）
-- ------------------------------------------------------------
INSERT INTO `dim_metric_dashboard_config` (`dashboard_code`, `metric_code`, `role_code`, `sort_order`) VALUES
('dashboard', 'sales_amount', 'ALL', 1),
('dashboard', 'actual_amount', 'ALL', 2),
('dashboard', 'refund_amount', 'ALL', 3),
('dashboard', 'order_count', 'ALL', 4),
('dashboard', 'paid_order_count', 'ALL', 5),
('dashboard', 'lead_count', 'ALL', 6),
('dashboard', 'valid_lead_count', 'ALL', 7),
('dashboard', 'new_customer_count', 'ALL', 8),
('dashboard', 'deal_customer_count', 'ALL', 9),
('dashboard', 'avg_order_amount', 'ALL', 10),
('dashboard', 'refund_rate', 'ALL', 11),
('dashboard', 'lead_convert_rate', 'ALL', 12),
('dashboard', 'customer_deal_rate', 'ALL', 13),
('dashboard', 'channel_cost_amount', 'ALL', 14),
('dashboard', 'roi', 'ALL', 15),
('dashboard', 'target_completion_rate', 'ALL', 16),
('realtime', 'sales_amount', 'ALL', 1),
('realtime', 'actual_amount', 'ALL', 2),
('realtime', 'order_count', 'ALL', 3),
('realtime', 'refund_amount', 'ALL', 4),
('realtime', 'lead_count', 'ALL', 5),
('realtime', 'new_customer_count', 'ALL', 6),
('realtime', 'deal_customer_count', 'ALL', 7),
('realtime', 'channel_cost_amount', 'ALL', 8),
('realtime', 'roi', 'ALL', 9);

-- ------------------------------------------------------------
-- 内置报表配置
-- ------------------------------------------------------------
INSERT INTO `analysis_report_config` (`report_code`, `report_name`, `report_type`, `metric_codes`, `dimension_codes`, `is_system`) VALUES
('DAILY_BIZ',     '经营日报',     'DAILY',   'sales_amount,actual_amount,refund_amount,order_count,lead_count,new_customer_count,deal_customer_count,roi', 'date', 1),
('DAILY_SALES',   '销售日报',     'DAILY',   'sales_amount,actual_amount,order_count,paid_order_count,avg_order_amount,refund_rate', 'date,dept,user', 1),
('DAILY_CHANNEL', '渠道日报',     'DAILY',   'lead_count,valid_lead_count,customer_count,deal_customer_count,sales_amount,channel_cost_amount,lead_cost,deal_cost,roi', 'date,channel', 1),
('DAILY_PRODUCT', '课程日报',     'DAILY',   'sales_amount,actual_amount,order_count,deal_customer_count,avg_order_amount,refund_rate', 'date,product', 1),
('DAILY_REFUND',  '退款日报',     'DAILY',   'refund_amount,refund_rate', 'date,dept,product,channel', 1),
('DAILY_TEAM',    '团队日报',     'DAILY',   'sales_amount,actual_amount,order_count,lead_count,deal_customer_count,per_capita_amount', 'date,dept', 1),
('WEEKLY_BIZ',    '经营周报',     'WEEKLY',  'sales_amount,actual_amount,refund_amount,order_count,lead_count,deal_customer_count,roi', 'date', 1),
('MONTHLY_BIZ',   '月度经营报表', 'MONTHLY', 'sales_amount,actual_amount,refund_amount,order_count,lead_count,new_customer_count,deal_customer_count,roi,target_completion_rate', 'date,dept', 1),
('MONTHLY_ROI',   '渠道ROI月报',  'MONTHLY', 'channel_cost_amount,lead_count,deal_customer_count,sales_amount,actual_amount,lead_cost,deal_cost,roi', 'date,channel', 1),
('MONTHLY_PRODUCT','课程销售月报','MONTHLY', 'sales_amount,actual_amount,order_count,deal_customer_count,avg_order_amount,refund_rate', 'date,product', 1);
