-- ============================================================
-- 09 权限初始化：菜单树 / 按钮权限 / 角色授权
-- ID 规则：一级目录 1-16；子菜单 = 父ID*100+序号；按钮/API 权限 10000+
-- ============================================================
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `yunlan`;

-- ------------------------------------------------------------
-- 一级目录
-- ------------------------------------------------------------
INSERT INTO `sys_permission` (`id`, `permission_code`, `permission_name`, `permission_type`, `parent_id`, `path`, `icon`, `sort_order`) VALUES
(1,  'dir:cockpit',   '数据驾驶舱',   'DIR', 0, '/cockpit',   'DataBoard',   1),
(2,  'dir:sales',     '销售分析',     'DIR', 0, '/sales',     'TrendCharts', 2),
(3,  'dir:orders',    '订单分析',     'DIR', 0, '/orders',    'Tickets',     3),
(4,  'dir:leads',     '线索分析',     'DIR', 0, '/leads',     'Aim',         4),
(5,  'dir:customers', '客户分析',     'DIR', 0, '/customers', 'User',        5),
(6,  'dir:channels',  '渠道分析',     'DIR', 0, '/channels',  'Connection',  6),
(7,  'dir:products',  '课程产品分析', 'DIR', 0, '/products',  'Reading',     7),
(8,  'dir:teams',     '团队分析',     'DIR', 0, '/teams',     'UserFilled',  8),
(9,  'dir:regions',   '地域分析',     'DIR', 0, '/regions',   'MapLocation', 9),
(10, 'dir:funnels',   '转化漏斗',     'DIR', 0, '/funnels',   'Filter',      10),
(11, 'dir:refunds',   '退款分析',     'DIR', 0, '/refunds',   'RefreshLeft', 11),
(12, 'dir:targets',   '目标与预算',   'DIR', 0, '/targets',   'Flag',        12),
(13, 'dir:reports',   '报表中心',     'DIR', 0, '/reports',   'Document',    13),
(14, 'dir:metrics',   '指标中心',     'DIR', 0, '/metrics',   'Compass',     14),
(15, 'dir:data',      '数据中心',     'DIR', 0, '/data',      'Coin',        15),
(16, 'dir:system',    '系统管理',     'DIR', 0, '/system',    'Setting',     16);

-- ------------------------------------------------------------
-- 子菜单
-- ------------------------------------------------------------
INSERT INTO `sys_permission` (`id`, `permission_code`, `permission_name`, `permission_type`, `parent_id`, `path`, `component`, `sort_order`) VALUES
-- 数据驾驶舱
(101, 'analysis:dashboard:view',      '经营总览',     'MENU', 1, '/cockpit/overview',        'analysis/cockpit/overview',        1),
(102, 'analysis:realtime:view',       '今日实时看板', 'MENU', 1, '/cockpit/realtime',        'analysis/cockpit/realtime',        2),
(103, 'analysis:cockpit:view',        '管理层驾驶舱', 'MENU', 1, '/cockpit/executive',       'analysis/cockpit/executive',       3),
(104, 'analysis:bigscreen:view',      '大屏展示',     'MENU', 1, '/cockpit/bigscreen',       'analysis/cockpit/bigscreen',       4),
(105, 'analysis:metric-monitor:view', '核心指标监控', 'MENU', 1, '/cockpit/metric-monitor',  'analysis/cockpit/metric-monitor',  5),
-- 销售分析
(201, 'analysis:sales:overview',      '销售概览',     'MENU', 2, '/sales/overview',      'analysis/sales/overview',      1),
(202, 'analysis:sales:trend',         '销售趋势分析', 'MENU', 2, '/sales/trend',         'analysis/sales/trend',         2),
(203, 'analysis:sales:user-rank',     '销售人员排行', 'MENU', 2, '/sales/user-rank',     'analysis/sales/user-rank',     3),
(204, 'analysis:sales:dept-rank',     '部门业绩排行', 'MENU', 2, '/sales/dept-rank',     'analysis/sales/dept-rank',     4),
(205, 'analysis:sales:detail',        '销售明细分析', 'MENU', 2, '/sales/detail',        'analysis/sales/detail',        5),
(206, 'analysis:sales:pay-method',    '支付方式分析', 'MENU', 2, '/sales/pay-method',    'analysis/sales/pay-method',    6),
(207, 'analysis:sales:avg-order',     '客单价分析',   'MENU', 2, '/sales/avg-order',     'analysis/sales/avg-order',     7),
(208, 'analysis:sales:refund-impact', '退款影响分析', 'MENU', 2, '/sales/refund-impact', 'analysis/sales/refund-impact', 8),
(209, 'analysis:sales:target',        '销售目标完成度','MENU', 2, '/sales/target',       'analysis/sales/target',        9),
-- 订单分析
(301, 'analysis:orders:overview',     '订单概览',     'MENU', 3, '/orders/overview',      'analysis/orders/overview',      1),
(302, 'analysis:orders:trend',        '订单趋势',     'MENU', 3, '/orders/trend',         'analysis/orders/trend',         2),
(303, 'analysis:orders:status',       '订单状态分布', 'MENU', 3, '/orders/status',        'analysis/orders/status',        3),
(304, 'analysis:orders:pay-status',   '支付状态分布', 'MENU', 3, '/orders/pay-status',    'analysis/orders/pay-status',    4),
(305, 'analysis:orders:pay-method',   '支付方式分布', 'MENU', 3, '/orders/pay-method',    'analysis/orders/pay-method',    5),
(306, 'analysis:orders:amount-range', '订单金额区间', 'MENU', 3, '/orders/amount-range',  'analysis/orders/amount-range',  6),
(307, 'analysis:orders:detail',       '订单明细',     'MENU', 3, '/orders/detail',        'analysis/orders/detail',        7),
(308, 'analysis:orders:abnormal',     '订单异常分析', 'MENU', 3, '/orders/abnormal',      'analysis/orders/abnormal',      8),
-- 线索分析
(401, 'analysis:leads:overview',       '线索概览',     'MENU', 4, '/leads/overview',       'analysis/leads/overview',       1),
(402, 'analysis:leads:source',         '线索来源分析', 'MENU', 4, '/leads/source',         'analysis/leads/source',         2),
(403, 'analysis:leads:trend',          '线索趋势分析', 'MENU', 4, '/leads/trend',          'analysis/leads/trend',          3),
(404, 'analysis:leads:intention',      '线索意向等级', 'MENU', 4, '/leads/intention',      'analysis/leads/intention',      4),
(405, 'analysis:leads:validity',       '线索有效性分析','MENU', 4, '/leads/validity',      'analysis/leads/validity',       5),
(406, 'analysis:leads:duplicate',      '线索重复分析', 'MENU', 4, '/leads/duplicate',      'analysis/leads/duplicate',      6),
(407, 'analysis:leads:conversion',     '线索转化分析', 'MENU', 4, '/leads/conversion',     'analysis/leads/conversion',     7),
(408, 'analysis:leads:first-response', '首次响应时长', 'MENU', 4, '/leads/first-response', 'analysis/leads/first-response', 8),
(409, 'analysis:leads:detail',         '线索明细',     'MENU', 4, '/leads/detail',         'analysis/leads/detail',         9),
-- 客户分析
(501, 'analysis:customers:overview',   '客户概览',     'MENU', 5, '/customers/overview',   'analysis/customers/overview',   1),
(502, 'analysis:customers:growth',     '客户增长分析', 'MENU', 5, '/customers/growth',     'analysis/customers/growth',     2),
(503, 'analysis:customers:source',     '客户来源分析', 'MENU', 5, '/customers/source',     'analysis/customers/source',     3),
(504, 'analysis:customers:deal',       '客户成交分析', 'MENU', 5, '/customers/deal',       'analysis/customers/deal',       4),
(505, 'analysis:customers:lost',       '客户流失分析', 'MENU', 5, '/customers/lost',       'analysis/customers/lost',       5),
(506, 'analysis:customers:region',     '客户地域分析', 'MENU', 5, '/customers/region',     'analysis/customers/region',     6),
(507, 'analysis:customers:value',      '客户价值分层', 'MENU', 5, '/customers/value',      'analysis/customers/value',      7),
(508, 'analysis:customers:repeat',     '客户复购分析', 'MENU', 5, '/customers/repeat',     'analysis/customers/repeat',     8),
(509, 'analysis:customers:detail',     '客户明细',     'MENU', 5, '/customers/detail',     'analysis/customers/detail',     9),
-- 渠道分析
(601, 'analysis:channels:overview',    '渠道概览',     'MENU', 6, '/channels/overview',    'analysis/channels/overview',    1),
(602, 'analysis:channels:rank',        '渠道来源排行', 'MENU', 6, '/channels/rank',        'analysis/channels/rank',        2),
(603, 'analysis:channels:funnel',      '渠道转化漏斗', 'MENU', 6, '/channels/funnel',      'analysis/channels/funnel',      3),
(604, 'analysis:channels:cost',        '渠道成本分析', 'MENU', 6, '/channels/cost',        'analysis/channels/cost',        4),
(605, 'analysis:channels:roi',         '渠道ROI分析',  'MENU', 6, '/channels/roi',         'analysis/channels/roi',         5),
(606, 'analysis:channels:trend',       '渠道趋势分析', 'MENU', 6, '/channels/trend',       'analysis/channels/trend',       6),
(607, 'analysis:channels:compare',     '渠道对比分析', 'MENU', 6, '/channels/compare',     'analysis/channels/compare',     7),
(608, 'analysis:channels:quality',     '渠道质量分析', 'MENU', 6, '/channels/quality',     'analysis/channels/quality',     8),
(609, 'analysis:channels:detail',      '渠道明细',     'MENU', 6, '/channels/detail',      'analysis/channels/detail',      9),
-- 课程产品分析
(701, 'analysis:products:overview',    '课程概览',     'MENU', 7, '/products/overview',    'analysis/products/overview',    1),
(702, 'analysis:products:sales-rank',  '课程销售排行', 'MENU', 7, '/products/sales-rank',  'analysis/products/sales-rank',  2),
(703, 'analysis:products:order-rank',  '课程订单排行', 'MENU', 7, '/products/order-rank',  'analysis/products/order-rank',  3),
(704, 'analysis:products:channel',     '课程渠道分布', 'MENU', 7, '/products/channel',     'analysis/products/channel',     4),
(705, 'analysis:products:refund',      '课程退款分析', 'MENU', 7, '/products/refund',      'analysis/products/refund',      5),
(706, 'analysis:products:avg-order',   '课程客单价分析','MENU', 7, '/products/avg-order',  'analysis/products/avg-order',   6),
(707, 'analysis:products:conversion',  '课程转化分析', 'MENU', 7, '/products/conversion',  'analysis/products/conversion',  7),
(708, 'analysis:products:detail',      '课程明细',     'MENU', 7, '/products/detail',      'analysis/products/detail',      8),
-- 团队分析
(801, 'analysis:teams:overview',       '团队概览',     'MENU', 8, '/teams/overview',       'analysis/teams/overview',       1),
(802, 'analysis:teams:rank',           '团队业绩排行', 'MENU', 8, '/teams/rank',           'analysis/teams/rank',           2),
(803, 'analysis:teams:trend-compare',  '团队趋势对比', 'MENU', 8, '/teams/trend-compare',  'analysis/teams/trend-compare',  3),
(804, 'analysis:teams:user-profile',   '销售个人画像', 'MENU', 8, '/teams/user-profile',   'analysis/teams/user-profile',   4),
(805, 'analysis:teams:new-old',        '新老销售对比', 'MENU', 8, '/teams/new-old',        'analysis/teams/new-old',        5),
(806, 'analysis:teams:contribution',   '部门贡献分析', 'MENU', 8, '/teams/contribution',   'analysis/teams/contribution',   6),
(807, 'analysis:teams:detail',         '团队明细',     'MENU', 8, '/teams/detail',         'analysis/teams/detail',         7),
-- 地域分析
(901, 'analysis:regions:map',          '地域销售热力图','MENU', 9, '/regions/map',         'analysis/regions/map',          1),
(902, 'analysis:regions:province',     '省份排行',     'MENU', 9, '/regions/province',     'analysis/regions/province',     2),
(903, 'analysis:regions:city',         '城市排行',     'MENU', 9, '/regions/city',         'analysis/regions/city',         3),
(904, 'analysis:regions:channel',      '地域渠道分布', 'MENU', 9, '/regions/channel',      'analysis/regions/channel',      4),
(905, 'analysis:regions:product',      '地域课程偏好', 'MENU', 9, '/regions/product',      'analysis/regions/product',      5),
(906, 'analysis:regions:detail',       '地域明细',     'MENU', 9, '/regions/detail',       'analysis/regions/detail',       6),
-- 转化漏斗
(1001, 'analysis:funnels:overall',     '总体转化漏斗', 'MENU', 10, '/funnels/overall',     'analysis/funnels/overall',     1),
(1002, 'analysis:funnels:channel',     '渠道转化漏斗', 'MENU', 10, '/funnels/channel',     'analysis/funnels/channel',     2),
(1003, 'analysis:funnels:product',     '课程转化漏斗', 'MENU', 10, '/funnels/product',     'analysis/funnels/product',     3),
(1004, 'analysis:funnels:user',        '销售转化漏斗', 'MENU', 10, '/funnels/user',        'analysis/funnels/user',        4),
(1005, 'analysis:funnels:dept',        '部门转化漏斗', 'MENU', 10, '/funnels/dept',        'analysis/funnels/dept',        5),
(1006, 'analysis:funnels:compare',     '漏斗对比分析', 'MENU', 10, '/funnels/compare',     'analysis/funnels/compare',     6),
-- 退款分析
(1101, 'analysis:refunds:overview',    '退款概览',     'MENU', 11, '/refunds/overview',    'analysis/refunds/overview',    1),
(1102, 'analysis:refunds:trend',       '退款趋势',     'MENU', 11, '/refunds/trend',       'analysis/refunds/trend',       2),
(1103, 'analysis:refunds:reason',      '退款原因分布', 'MENU', 11, '/refunds/reason',      'analysis/refunds/reason',      3),
(1104, 'analysis:refunds:product-rank','课程退款排行', 'MENU', 11, '/refunds/product-rank','analysis/refunds/product-rank',4),
(1105, 'analysis:refunds:channel-rank','渠道退款排行', 'MENU', 11, '/refunds/channel-rank','analysis/refunds/channel-rank',5),
(1106, 'analysis:refunds:user-rank',   '销售退款排行', 'MENU', 11, '/refunds/user-rank',   'analysis/refunds/user-rank',   6),
(1107, 'analysis:refunds:detail',      '退款明细',     'MENU', 11, '/refunds/detail',      'analysis/refunds/detail',      7),
-- 目标与预算
(1201, 'analysis:targets:sales-config',  '销售目标配置', 'MENU', 12, '/targets/sales-config',  'analysis/targets/sales-config',  1),
(1202, 'analysis:targets:dept-config',   '部门目标配置', 'MENU', 12, '/targets/dept-config',   'analysis/targets/dept-config',   2),
(1203, 'analysis:targets:budget-config', '渠道预算配置', 'MENU', 12, '/targets/budget-config', 'analysis/targets/budget-config', 3),
(1204, 'analysis:targets:completion',    '目标完成度',   'MENU', 12, '/targets/completion',    'analysis/targets/completion',    4),
(1205, 'analysis:targets:budget-usage',  '预算消耗分析', 'MENU', 12, '/targets/budget-usage',  'analysis/targets/budget-usage',  5),
(1206, 'analysis:targets:alert',         '目标预警',     'MENU', 12, '/targets/alert',         'analysis/targets/alert',         6),
-- 报表中心
(1301, 'analysis:reports:daily-biz',     '经营日报',     'MENU', 13, '/reports/daily-biz',     'report/daily-biz',     1),
(1302, 'analysis:reports:daily-sales',   '销售日报',     'MENU', 13, '/reports/daily-sales',   'report/daily-sales',   2),
(1303, 'analysis:reports:daily-channel', '渠道日报',     'MENU', 13, '/reports/daily-channel', 'report/daily-channel', 3),
(1304, 'analysis:reports:daily-product', '课程日报',     'MENU', 13, '/reports/daily-product', 'report/daily-product', 4),
(1305, 'analysis:reports:daily-refund',  '退款日报',     'MENU', 13, '/reports/daily-refund',  'report/daily-refund',  5),
(1306, 'analysis:reports:monthly',       '月度经营报表', 'MENU', 13, '/reports/monthly',       'report/monthly',       6),
(1307, 'analysis:reports:custom',        '自定义报表',   'MENU', 13, '/reports/custom',        'report/custom',        7),
(1308, 'analysis:reports:export-record', '导出记录',     'MENU', 13, '/reports/export-record', 'report/export-record', 8),
-- 指标中心
(1401, 'analysis:metrics:dict',          '指标字典',     'MENU', 14, '/metrics/dict',          'metric/dict',          1),
(1402, 'analysis:metrics:caliber',       '指标口径说明', 'MENU', 14, '/metrics/caliber',       'metric/caliber',       2),
(1403, 'analysis:metrics:category',      '指标分类管理', 'MENU', 14, '/metrics/category',      'metric/category',      3),
(1404, 'analysis:metrics:dashboard-config','看板指标配置','MENU', 14, '/metrics/dashboard-config','metric/dashboard-config', 4),
(1405, 'analysis:metrics:abnormal',      '指标异常监控', 'MENU', 14, '/metrics/abnormal',      'metric/abnormal',      5),
-- 数据中心
(1501, 'data:source:view',    '数据源管理',   'MENU', 15, '/data/source',      'data/source',      1),
(1502, 'data:import:view',    'Excel导入',    'MENU', 15, '/data/import',      'data/import',      2),
(1503, 'data:import:task',    '导入任务',     'MENU', 15, '/data/import-task', 'data/import-task', 3),
(1504, 'data:quality:view',   '数据质量监控', 'MENU', 15, '/data/quality',     'data/quality',     4),
(1505, 'data:clean:view',     '数据清洗记录', 'MENU', 15, '/data/clean-log',   'data/clean-log',   5),
(1506, 'data:job:view',       '汇总任务记录', 'MENU', 15, '/data/job-log',     'data/job-log',     6),
(1507, 'data:sync:view',      '数据同步日志', 'MENU', 15, '/data/sync-log',    'data/sync-log',    7),
-- 系统管理
(1601, 'system:user:view',    '用户管理',     'MENU', 16, '/system/user',          'system/user',          1),
(1602, 'system:role:view',    '角色管理',     'MENU', 16, '/system/role',          'system/role',          2),
(1603, 'system:menu:view',    '菜单权限',     'MENU', 16, '/system/menu',          'system/menu',          3),
(1604, 'system:dept:view',    '部门管理',     'MENU', 16, '/system/dept',          'system/dept',          4),
(1605, 'system:datascope:view','数据权限',    'MENU', 16, '/system/data-scope',    'system/data-scope',    5),
(1606, 'system:dict:view',    '字典管理',     'MENU', 16, '/system/dict',          'system/dict',          6),
(1607, 'system:oplog:view',   '操作日志',     'MENU', 16, '/system/operation-log', 'system/operation-log', 7),
(1608, 'system:loginlog:view','登录日志',     'MENU', 16, '/system/login-log',     'system/login-log',     8);

-- ------------------------------------------------------------
-- 按钮 / API 权限（模块级，后端 @PreAuthorize 使用）
-- ------------------------------------------------------------
INSERT INTO `sys_permission` (`id`, `permission_code`, `permission_name`, `permission_type`, `parent_id`, `sort_order`) VALUES
(10001, 'analysis:sales:view',        '销售分析-查看',   'API',    2,  1),
(10002, 'analysis:sales:export',      '销售分析-导出',   'BUTTON', 2,  2),
(10003, 'analysis:orders:view',       '订单分析-查看',   'API',    3,  1),
(10004, 'analysis:orders:export',     '订单分析-导出',   'BUTTON', 3,  2),
(10005, 'analysis:leads:view',        '线索分析-查看',   'API',    4,  1),
(10006, 'analysis:leads:export',      '线索分析-导出',   'BUTTON', 4,  2),
(10007, 'analysis:customers:view',    '客户分析-查看',   'API',    5,  1),
(10008, 'analysis:customers:export',  '客户分析-导出',   'BUTTON', 5,  2),
(10009, 'analysis:channels:view',     '渠道分析-查看',   'API',    6,  1),
(10010, 'analysis:channels:export',   '渠道分析-导出',   'BUTTON', 6,  2),
(10011, 'analysis:products:view',     '课程分析-查看',   'API',    7,  1),
(10012, 'analysis:products:export',   '课程分析-导出',   'BUTTON', 7,  2),
(10013, 'analysis:teams:view',        '团队分析-查看',   'API',    8,  1),
(10014, 'analysis:teams:export',      '团队分析-导出',   'BUTTON', 8,  2),
(10015, 'analysis:regions:view',      '地域分析-查看',   'API',    9,  1),
(10016, 'analysis:regions:export',    '地域分析-导出',   'BUTTON', 9,  2),
(10017, 'analysis:funnels:view',      '漏斗分析-查看',   'API',    10, 1),
(10018, 'analysis:refunds:view',      '退款分析-查看',   'API',    11, 1),
(10019, 'analysis:refunds:export',    '退款分析-导出',   'BUTTON', 11, 2),
(10020, 'analysis:targets:view',      '目标预算-查看',   'API',    12, 1),
(10021, 'analysis:targets:edit',      '目标预算-编辑',   'BUTTON', 12, 2),
(10022, 'analysis:reports:view',      '报表中心-查看',   'API',    13, 1),
(10023, 'analysis:reports:export',    '报表中心-导出',   'BUTTON', 13, 2),
(10024, 'analysis:metrics:view',      '指标中心-查看',   'API',    14, 1),
(10025, 'analysis:metrics:edit',      '指标中心-编辑',   'BUTTON', 14, 2),
(10026, 'data:import:upload',         '数据导入-上传',   'BUTTON', 15, 1),
(10027, 'data:import:error-download', '数据导入-错误下载','BUTTON', 15, 2),
(10029, 'data:quality:check',         '数据质量-手动检查','BUTTON', 15, 4),
(10030, 'data:job:execute',           '汇总任务-手动执行','BUTTON', 15, 5),
(10031, 'data:sensitive:phone:view',  '敏感数据-完整手机号','API',  15, 6),
(10032, 'system:user:edit',           '用户管理-编辑',   'BUTTON', 16, 1),
(10033, 'system:role:edit',           '角色管理-编辑',   'BUTTON', 16, 2),
(10034, 'system:menu:edit',           '菜单权限-编辑',   'BUTTON', 16, 3),
(10035, 'system:dept:edit',           '部门管理-编辑',   'BUTTON', 16, 4);

-- ------------------------------------------------------------
-- 角色授权
-- ------------------------------------------------------------
-- ADMIN：全部权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission` WHERE deleted = 0;

-- BOSS：全部分析/报表/指标查看 + 导出 + 完整手机号，不含系统管理和数据中心写操作
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, id FROM `sys_permission`
WHERE deleted = 0 AND (
  parent_id IN (1,2,3,4,5,6,7,8,9,10,11,12,13,14) OR id IN (1,2,3,4,5,6,7,8,9,10,11,12,13,14)
  OR permission_code IN ('data:sensitive:phone:view')
) AND permission_code NOT IN ('analysis:targets:edit','analysis:metrics:edit');

-- SALES_MANAGER：驾驶舱 + 销售/订单/线索/客户/团队/漏斗/退款 + 目标查看 + 导出 + 完整手机号
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM `sys_permission`
WHERE deleted = 0 AND (
  id IN (1,101,102,2,3,4,5,8,10,11,12)
  OR parent_id IN (2,3,4,5,8,10,11)
  OR permission_code IN ('analysis:targets:view','analysis:targets:completion','analysis:targets:alert','data:sensitive:phone:view')
) AND permission_code NOT IN ('analysis:targets:edit');

-- SALES：销售/订单/线索/客户查看（仅本人数据，不可导出、无完整手机号）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 4, id FROM `sys_permission`
WHERE deleted = 0 AND (
  id IN (2,3,4,5)
  OR (parent_id IN (2,3,4,5) AND permission_type = 'MENU')
  OR permission_code IN ('analysis:sales:view','analysis:orders:view','analysis:leads:view','analysis:customers:view')
);

-- OPERATION：驾驶舱 + 渠道/线索/漏斗/课程 + 目标预算 + 数据中心（手机号脱敏）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 5, id FROM `sys_permission`
WHERE deleted = 0 AND (
  id IN (1,101,102,4,6,7,10,12,15)
  OR parent_id IN (4,6,7,10,12,15)
  OR permission_code IN ('analysis:leads:view','analysis:channels:view','analysis:channels:export',
                         'analysis:products:view','analysis:funnels:view','analysis:targets:view',
                         'analysis:targets:edit','data:import:upload','data:import:error-download',
                         'data:quality:check')
);

-- FINANCE：驾驶舱 + 销售/订单/退款/报表 + 导出 + 完整手机号
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 6, id FROM `sys_permission`
WHERE deleted = 0 AND (
  id IN (1,101,102,2,3,11,13)
  OR parent_id IN (2,3,11,13)
  OR permission_code IN ('data:sensitive:phone:view')
);

-- DATA_ANALYST：全部分析 + 指标中心编辑 + 数据中心 + 报表（手机号脱敏）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 7, id FROM `sys_permission`
WHERE deleted = 0 AND (
  id BETWEEN 1 AND 15
  OR parent_id BETWEEN 1 AND 15
) AND permission_code NOT IN ('data:sensitive:phone:view');

-- AUDITOR：经营总览查看 + 操作日志/登录日志
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 8, id FROM `sys_permission`
WHERE deleted = 0 AND (
  id IN (1,101,16,1607,1608)
);

-- SALES 补充：经营总览查看（数据权限已隔离为仅本人）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 4, id FROM `sys_permission`
WHERE permission_code IN ('dir:cockpit', 'analysis:dashboard:view') AND deleted = 0;
