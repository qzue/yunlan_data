# Codex Prompt：完成「云揽 · 极复杂数据统计看板平台」

> 适用对象：Codex / Claude Code / Cursor / 其他 AI 编程工具  
> 项目类型：公司内部数据统计、经营分析、销售管理看板  
> 重点范围：数据接入、统计口径、指标体系、看板展示、RBAC 权限、数据权限、缓存、导入导出、审计、性能优化  
> 明确排除：不做线索分配、不做客户跟进流程、不做商机流转、不做销售过程管理，只做数据统计与分析看板。

---

## 0. 你的角色

你是一名资深全栈工程师，同时具备以下能力：

- Java Spring Boot 后端架构能力
- MySQL 数据建模与 SQL 性能优化能力
- Redis 缓存设计能力
- Vue3 企业后台前端开发能力
- ECharts / 数据可视化能力
- RBAC 权限与数据权限设计能力
- 企业级报表、导入导出、审计日志设计能力
- 面向线上运行系统的工程化交付能力

请你不要写 Demo，不要只做静态页面，不要只做几个简单统计接口。这个系统要按真实线上运行的复杂数据分析平台设计和开发。

---

## 1. 项目名称

**云揽 · 极复杂数据统计看板平台**

项目定位：

这是一个公司内部使用的复杂经营数据分析平台，主要服务于课程销售业务，例如：

- 消防工程师课程
- 公务员考试课程
- 建造师课程
- 教师资格课程
- 其他职业考试课程

平台用于把公司分散在订单、客户、线索、渠道、课程产品、销售人员、部门、退款、渠道成本、Excel 导入数据中的信息统一汇总，形成经营看板、销售看板、渠道看板、客户看板、课程看板、团队看板、ROI 看板、趋势分析和管理报表。

系统核心目标：

- 管理层看经营全局
- 销售主管看团队业绩
- 运营人员看渠道效果
- 财务人员看订单、实收和退款
- 普通销售只能看自己相关统计
- 支持高维度筛选、图表展示、表格明细、Excel 导出
- 支持复杂指标口径、缓存、权限过滤、审计日志

---

## 2. 明确边界

本项目是 **数据统计看板系统**，不是完整 CRM 流程系统。

### 2.1 需要做

需要做：

- 数据统计
- 指标看板
- 趋势分析
- 维度筛选
- 渠道 ROI
- 销售业绩排行
- 部门业绩排行
- 课程销售分析
- 客户结构分析
- 线索来源分析
- 订单分析
- 退款分析
- 数据导入
- 数据导出
- 报表中心
- 指标字典
- RBAC 权限
- 数据权限
- 数据脱敏
- 操作日志
- 数据质量监控
- 复杂图表展示

### 2.2 不需要做

不要做：

- 线索分配
- 线索转客户
- 客户跟进
- 跟进记录录入
- 商机推进流程
- 销售任务流转
- 审批流
- 客服工单流转
- 门店管理
- 商品库存
- 购物车
- 物流配送

### 2.3 禁止出现门店概念

本系统没有门店概念。禁止设计以下表、字段、页面和接口：

```text
store
shop
门店
店铺
商户门店
门店业绩
门店排行
门店分析
```

---

## 3. 前端模板要求：必须直接套用 GitHub 开源模板

### 3.1 选定模板

前端不要从零写后台框架，必须直接套用以下 GitHub Vue 模板：

**Art Design Pro**

GitHub：

```text
https://github.com/Daymychen/art-design-pro
```

模板定位：

- Vue3
- TypeScript
- Vite
- Element Plus
- Tailwind CSS
- 适合中后台系统
- 视觉效果好
- 自带布局、菜单、主题、表格、表单、交互、页面过渡
- MIT License

### 3.2 使用方式

前端请基于 Art Design Pro 二次开发：

```bash
pnpm install
pnpm dev
pnpm build
```

如果需要清理模板演示数据，可按模板内置能力执行：

```bash
pnpm clean:dev
```

### 3.3 二次开发原则

必须遵守：

1. 不要自己从零搭管理后台框架。
2. 不要重写 layout、sidebar、tabs、theme、login、基础路由。
3. 复用 Art Design Pro 的整体视觉风格。
4. 复用模板已有的表格、表单、卡片、菜单、图表容器、主题配置。
5. 新增业务页面必须保持与模板风格一致。
6. 菜单和路由按照模板既有规范添加。
7. 请求封装沿用模板现有 axios/request 结构。
8. 权限路由要接入后端 RBAC 菜单权限。
9. 不要引入另一个 UI 框架。
10. ECharts 可以新增，但整体容器、卡片和布局复用模板风格。

### 3.4 页面风格要求

整体风格：

- 企业级
- 现代
- 清晰
- 高级
- 数据密度高
- 适合管理层大屏和后台看板

颜色和设计：

- 保留模板主题能力
- 默认使用蓝色 / 科技感主题
- 支持暗色模式
- 支持紧凑布局
- 指标卡片突出数字
- 图表区域保持留白和分区
- 大屏页面可以采用更强视觉化设计

---

## 4. 技术栈要求

### 4.1 后端

- Java 17 或项目现有版本
- Spring Boot 3.x 或项目现有版本
- MySQL 8.x，固定使用 MySQL，不使用 PostgreSQL / Oracle / SQL Server / ClickHouse
- Redis
- MyBatis-Plus
- EasyExcel
- Spring Security 或项目现有权限框架
- Hibernate Validator
- Lombok
- Jackson
- Maven 或 Gradle，优先沿用现有项目

### 4.2 前端

- Art Design Pro
- Vue3
- TypeScript
- Vite
- Element Plus
- Tailwind CSS
- Pinia
- Vue Router
- Axios
- ECharts

### 4.3 工程要求

1. 如果已有项目，先扫描现有目录、依赖、接口规范、返回结构、权限体系。
2. 优先沿用现有项目规范。
3. 如果没有现有项目，则按本文档设计新项目。
4. 所有代码必须可编译、可运行、可维护。
5. 所有新增接口必须具备权限校验。
6. 所有统计查询必须具备数据权限过滤。
7. 所有导出必须具备数据权限过滤和操作日志。

---

## 5. 总体架构

### 5.1 后端模块建议

```text
backend
├── common
│   ├── result
│   ├── page
│   ├── exception
│   ├── validator
│   ├── security
│   ├── datapermission
│   ├── cache
│   ├── excel
│   ├── log
│   ├── dict
│   └── util
├── system
│   ├── user
│   ├── role
│   ├── permission
│   ├── dept
│   ├── menu
│   ├── dict
│   ├── loginlog
│   └── operationlog
├── data
│   ├── source
│   ├── importtask
│   ├── quality
│   ├── snapshot
│   └── sync
├── analysis
│   ├── dashboard
│   ├── sales
│   ├── order
│   ├── customer
│   ├── lead
│   ├── channel
│   ├── product
│   ├── team
│   ├── dept
│   ├── region
│   ├── refund
│   ├── roi
│   ├── funnel
│   ├── target
│   ├── report
│   ├── bigscreen
│   ├── metric
│   └── export
└── task
    ├── snapshot
    ├── cache
    ├── report
    └── cleanup
```

### 5.2 前端模块建议

基于 Art Design Pro：

```text
frontend
├── src
│   ├── api
│   │   ├── analysis
│   │   ├── system
│   │   ├── data
│   │   └── report
│   ├── views
│   │   ├── analysis
│   │   ├── bigscreen
│   │   ├── data-center
│   │   ├── report-center
│   │   ├── metric-center
│   │   └── system
│   ├── components
│   │   ├── analysis
│   │   ├── charts
│   │   ├── metric-card
│   │   ├── filter-panel
│   │   └── export-button
│   ├── router
│   ├── store
│   └── utils
```

---

## 6. 数据分层设计

为了让这个数据平台更像线上运行的复杂数据系统，请按数据分层思路设计。

### 6.1 ODS 原始数据层

保存外部导入或同步过来的原始数据。

建议表：

```text
ods_lead_raw
ods_customer_raw
ods_order_raw
ods_payment_raw
ods_refund_raw
ods_channel_cost_raw
ods_product_raw
```

用途：

- Excel 导入原始数据落地
- 第三方系统同步原始数据落地
- 保留原始字段，方便排查问题
- 支持导入错误追踪

### 6.2 DWD 明细事实层

清洗后的业务明细数据。

建议表：

```text
dwd_lead_detail
dwd_customer_detail
dwd_order_detail
dwd_payment_detail
dwd_refund_detail
dwd_channel_cost_detail
```

用途：

- 作为统计查询的基础明细表
- 字段标准化
- 状态标准化
- 渠道、销售、部门、课程产品等维度统一

### 6.3 DIM 维度层

维度表。

建议表：

```text
dim_channel
dim_product
dim_sales_user
dim_dept
dim_region
dim_date
dim_metric
dim_dict
```

用途：

- 渠道维度
- 课程产品维度
- 销售人员维度
- 部门维度
- 地域维度
- 日期维度
- 指标字典

### 6.4 DWS 汇总层

面向统计分析的日粒度汇总表。

建议表：

```text
dws_sales_daily
dws_order_daily
dws_lead_daily
dws_customer_daily
dws_channel_daily
dws_product_daily
dws_team_daily
dws_dept_daily
dws_region_daily
dws_refund_daily
```

用途：

- 加速看板查询
- 支持按日、周、月、季度、年统计
- 减少大表实时 group by 压力

### 6.5 ADS 应用层

面向看板和报表的聚合结果。

建议表：

```text
ads_dashboard_summary
ads_sales_rank
ads_channel_roi
ads_product_rank
ads_team_rank
ads_funnel_summary
ads_bigscreen_summary
```

用途：

- 管理层看板
- 大屏展示
- 固定报表
- 高并发查询场景

---

## 7. 数据库通用规范

所有业务表必须包含：

```sql
id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
created_by BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
updated_by BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
PRIMARY KEY (id)
```

重要表还需要：

```sql
status TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
remark VARCHAR(500) DEFAULT NULL COMMENT '备注'
```

要求：

1. 金额字段使用 `DECIMAL(14,2)` 或更高精度。
2. 比率字段使用 `DECIMAL(10,4)`。
3. 禁止使用 double / float 存金额。
4. 所有时间字段明确口径。
5. 高频筛选字段必须有索引。
6. 编号字段必须有唯一索引。
7. 删除使用逻辑删除。
8. 大字段如原始 JSON 使用 TEXT / JSON。
9. 不要 SELECT *。
10. 不要将权限只放在前端。

### 7.1 MySQL 专用设计要求

本项目数据库固定使用 **MySQL 8.x**。请按 MySQL 线上生产环境标准设计，不要输出 PostgreSQL、Oracle、SQL Server、ClickHouse 专用语法。

MySQL 设计要求：

1. 存储引擎统一使用 `InnoDB`。
2. 字符集使用 `utf8mb4`。
3. 排序规则建议使用 `utf8mb4_0900_ai_ci`；如果项目已有统一排序规则，沿用现有项目。
4. 主键使用 `BIGINT UNSIGNED AUTO_INCREMENT`，不要使用 UUID 作为主键。
5. 编号字段如 `order_no`、`lead_no`、`customer_no` 使用业务唯一索引。
6. 金额字段使用 `DECIMAL(14,2)` 或 `DECIMAL(16,2)`。
7. 比率字段使用 `DECIMAL(10,4)`，前端展示时再格式化为百分比。
8. 日期字段按统计粒度区分：明细表使用 `DATETIME`，日汇总表使用 `DATE`。
9. JSON 原始数据字段可使用 MySQL `JSON` 类型；如果项目兼容性要求更高，也可以使用 `LONGTEXT`。
10. 所有表必须有 `deleted` 逻辑删除字段，并把 `deleted` 放入常用组合索引末尾或前缀，按实际查询选择。
11. 所有高频统计表必须建立组合索引，禁止只建一堆单列索引。
12. 大表查询禁止 `SELECT *`，只查页面和接口需要的字段。
13. 时间范围查询必须避免对索引列使用函数，例如避免 `DATE(pay_time) = ?` 直接作用在 `pay_time` 上。
14. 趋势统计需要按天聚合时，优先查 DWS 日汇总表；如果查明细表，要使用时间范围过滤后再聚合。
15. 明细分页必须带稳定排序字段，例如 `ORDER BY pay_time DESC, id DESC`。
16. 导出大数据量必须按 `id` 或时间窗口分批查询，避免一次性加载到内存。
17. SQL 中所有条件必须参数绑定，禁止字符串拼接造成 SQL 注入。
18. MyBatis XML 中动态 `IN` 条件要处理空集合，避免生成非法 SQL 或全表查询。
19. 生产查询默认限制时间范围；没有时间范围时默认最近 30 天。
20. 全年、跨年、全量统计必须优先走汇总表，不允许实时扫千万级明细表。

建表语句格式要求：

```sql
CREATE TABLE `dwd_order_detail` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号',
  `customer_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '客户ID',
  `sales_user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '销售人员ID',
  `dept_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '部门ID',
  `channel_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '渠道ID',
  `product_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '课程产品ID',
  `pay_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '支付金额',
  `refund_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `actual_amount` DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '实收金额',
  `order_status` TINYINT NOT NULL COMMENT '订单状态',
  `pay_status` TINYINT NOT NULL COMMENT '支付状态',
  `order_time` DATETIME DEFAULT NULL COMMENT '下单时间',
  `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '更新人ID',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_pay_time_deleted` (`pay_time`, `deleted`),
  KEY `idx_dept_pay_time_deleted` (`dept_id`, `pay_time`, `deleted`),
  KEY `idx_user_pay_time_deleted` (`sales_user_id`, `pay_time`, `deleted`),
  KEY `idx_channel_pay_time_deleted` (`channel_id`, `pay_time`, `deleted`),
  KEY `idx_product_pay_time_deleted` (`product_id`, `pay_time`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单明细事实表';
```

### 7.2 MySQL 数据量与表设计策略

预估数据量：

```text
订单明细：10 万 - 500 万
线索明细：10 万 - 1000 万
客户明细：10 万 - 500 万
渠道成本：1 万 - 100 万
跟进/行为明细，如有外部导入：50 万 - 2000 万
DWS 日汇总表：按日期、部门、销售、渠道、课程产品组合增长
```

设计策略：

1. 明细表负责追溯，汇总表负责高频统计。
2. 看板首页、趋势图、排行图、ROI 图优先读取 DWS / ADS 汇总表。
3. 明细列表、导出、数据追溯再读取 DWD 明细表。
4. 超大明细表预留按月分区或按月归档方案。
5. MySQL 分区不是必须一开始就启用，但建模时要保证时间字段可支持后续 `RANGE` 分区。
6. 如使用分区表，分区字段必须参与唯一键设计，避免 MySQL 分区唯一索引限制导致建表失败。
7. 统计汇总任务要支持重跑指定日期，避免数据修正后报表不一致。
8. 导入数据修正后，需要支持按日期、渠道、销售、产品维度重算汇总表。
9. 对于复杂报表，不要每次实时多表 JOIN 大表计算，优先沉淀到汇总表。
10. 对手机号、客户名等模糊查询，不要影响统计主链路；必要时增加搜索专用字段或单独接口。

### 7.3 MySQL 汇总表建议

请至少设计以下汇总表，支撑复杂看板性能：

```text
dws_sales_daily              销售日汇总
dws_channel_daily            渠道日汇总
dws_product_daily            课程产品日汇总
dws_dept_daily               部门日汇总
dws_sales_user_daily         销售人员日汇总
dws_customer_daily           客户日汇总
dws_lead_daily               线索日汇总
dws_refund_daily             退款日汇总
dws_funnel_daily             转化漏斗日汇总
ads_dashboard_summary        经营概览应用汇总
ads_channel_roi              渠道 ROI 应用汇总
ads_bigscreen_summary        大屏应用汇总
```

汇总表字段建议：

```text
stat_date
dept_id
sales_user_id
channel_id
product_id
lead_count
valid_lead_count
customer_count
new_customer_count
deal_customer_count
order_count
paid_order_count
sales_amount
refund_amount
actual_amount
channel_cost_amount
roi
created_time
updated_time
deleted
```

汇总表唯一键建议：

```sql
UNIQUE KEY `uk_stat_dim` (`stat_date`, `dept_id`, `sales_user_id`, `channel_id`, `product_id`)
```

如果某些维度没有值，统一使用 `0` 表示“全部 / 未指定”，不要使用 NULL 参与唯一键。

---

## 8. RBAC 权限体系

### 8.1 系统用户表 sys_user

字段：

```text
id
username
password
real_name
phone
email
avatar
dept_id
position_name
status
last_login_time
password_updated_time
created_time
updated_time
created_by
updated_by
deleted
```

### 8.2 角色表 sys_role

字段：

```text
id
role_code
role_name
role_type
data_scope
status
remark
created_time
updated_time
created_by
updated_by
deleted
```

角色：

```text
ADMIN           系统管理员
BOSS            管理层
SALES_MANAGER   销售主管
SALES           销售人员
OPERATION       运营人员
FINANCE         财务人员
DATA_ANALYST    数据分析师
AUDITOR         审计人员
```

### 8.3 权限表 sys_permission

字段：

```text
id
permission_code
permission_name
permission_type
parent_id
path
component
api_path
http_method
icon
sort_order
visible
status
created_time
updated_time
created_by
updated_by
deleted
```

permission_type：

```text
MENU
BUTTON
API
```

### 8.4 部门表 sys_dept

字段：

```text
id
parent_id
dept_code
dept_name
leader_user_id
ancestors
sort_order
status
created_time
updated_time
created_by
updated_by
deleted
```

### 8.5 关系表

```text
sys_user_role
sys_role_permission
sys_role_dept
```

### 8.6 数据权限范围

```text
1 全部数据
2 本部门及下级部门数据
3 本部门数据
4 仅本人数据
5 自定义部门数据
```

要求：

1. 所有分析接口必须接入数据权限。
2. 所有导出接口必须接入数据权限。
3. 前端只负责菜单和按钮展示，不作为安全边界。
4. 普通销售不能通过修改 salesUserId 查看别人数据。
5. 查询参数中的 deptId、salesUserId 必须和当前登录用户数据权限取交集。
6. 没有权限的数据返回空或权限错误，按项目统一规范处理。

---

## 9. 数据权限字段映射

不同数据表的数据权限字段：

```text
dwd_lead_detail           sales_user_id / dept_id
dwd_customer_detail       sales_user_id / dept_id
dwd_order_detail          sales_user_id / dept_id
dwd_payment_detail        sales_user_id / dept_id
dwd_refund_detail         sales_user_id / dept_id
dws_sales_daily           sales_user_id / dept_id
dws_channel_daily         sales_user_id / dept_id / channel_id
dws_product_daily         sales_user_id / dept_id / product_id
dws_team_daily            dept_id
ads_dashboard_summary     dept_id / sales_user_id
```

设计统一数据权限对象：

```java
public class DataPermissionCondition {
    private Boolean allData;
    private Long userId;
    private List<Long> deptIds;
    private List<Long> salesUserIds;
    private Integer dataScope;
}
```

Mapper 查询必须接收：

```java
AnalysisQuery query
DataPermissionCondition permission
```

---

## 10. 核心维度设计

### 10.1 渠道维度 dim_channel

字段：

```text
id
channel_code
channel_name
channel_type
parent_id
platform_name
account_name
cost_type
status
sort_order
remark
created_time
updated_time
created_by
updated_by
deleted
```

channel_type：

```text
1 内容平台
2 搜索投放
3 私域渠道
4 人工导入
5 转介绍
6 线下活动
7 电话渠道
8 表单渠道
99 其他
```

初始化渠道：

```text
抖音
小红书
百度搜索
Excel导入
电话咨询
表单留资
老客户转介绍
企微私域
朋友圈
线下活动
其他
```

### 10.2 课程产品维度 dim_product

字段：

```text
id
product_code
product_name
product_category
subject_type
course_level
original_price
sale_price
valid_days
status
sort_order
remark
created_time
updated_time
created_by
updated_by
deleted
```

课程类型：

```text
消防工程师
公务员考试
建造师
教师资格
其他职业考试
```

### 10.3 销售人员维度 dim_sales_user

可由 sys_user 同步生成。

字段：

```text
id
user_id
real_name
phone
dept_id
dept_name
position_name
status
entry_date
leave_date
created_time
updated_time
deleted
```

### 10.4 部门维度 dim_dept

可由 sys_dept 同步生成。

字段：

```text
id
dept_id
dept_name
parent_dept_id
ancestors
level
leader_user_id
status
created_time
updated_time
deleted
```

### 10.5 地域维度 dim_region

字段：

```text
id
province_code
province_name
city_code
city_name
region_level
sort_order
status
created_time
updated_time
deleted
```

### 10.6 日期维度 dim_date

字段：

```text
id
date_value
year
quarter
month
week_of_year
day_of_month
day_of_week
is_weekend
is_holiday
created_time
updated_time
```

### 10.7 指标字典 dim_metric

字段：

```text
id
metric_code
metric_name
metric_category
metric_unit
metric_desc
calculation_rule
data_source
sort_order
status
created_time
updated_time
created_by
updated_by
deleted
```

用途：

- 管理指标名称
- 管理指标口径
- 管理指标单位
- 管理指标展示顺序
- 让前端部分看板可以动态渲染指标卡片

---

## 11. 明细事实表设计

### 11.1 线索明细 dwd_lead_detail

注意：只作为统计数据，不做线索流转。

字段：

```text
id
lead_no
lead_name
phone
phone_mask
channel_id
channel_name
product_id
product_name
sales_user_id
sales_user_name
dept_id
dept_name
province
city
lead_status
intention_level
is_valid
is_duplicate
is_converted
first_contact_minutes
created_time
converted_time
source_created_time
updated_time
created_by
updated_by
deleted
```

### 11.2 客户明细 dwd_customer_detail

字段：

```text
id
customer_no
customer_name
phone
phone_mask
channel_id
channel_name
product_id
product_name
sales_user_id
sales_user_name
dept_id
dept_name
province
city
customer_status
customer_level
intention_level
is_deal
is_lost
first_contact_time
deal_time
lost_time
follow_count
order_count
total_order_amount
total_paid_amount
total_refund_amount
source_created_time
created_time
updated_time
created_by
updated_by
deleted
```

### 11.3 订单明细 dwd_order_detail

字段：

```text
id
order_no
customer_no
customer_name
phone
phone_mask
channel_id
channel_name
product_id
product_name
sales_user_id
sales_user_name
dept_id
dept_name
province
city
order_amount
discount_amount
pay_amount
refund_amount
actual_amount
order_status
pay_status
pay_method
order_time
pay_time
refund_time
source_created_time
created_time
updated_time
created_by
updated_by
deleted
```

### 11.4 支付明细 dwd_payment_detail

字段：

```text
id
payment_no
order_no
customer_no
channel_id
channel_name
product_id
product_name
sales_user_id
sales_user_name
dept_id
dept_name
payment_amount
payment_method
payment_status
payment_time
transaction_no
created_time
updated_time
created_by
updated_by
deleted
```

### 11.5 退款明细 dwd_refund_detail

字段：

```text
id
refund_no
order_no
customer_no
channel_id
channel_name
product_id
product_name
sales_user_id
sales_user_name
dept_id
dept_name
refund_amount
refund_reason
refund_status
refund_time
created_time
updated_time
created_by
updated_by
deleted
```

### 11.6 渠道成本明细 dwd_channel_cost_detail

字段：

```text
id
channel_id
channel_name
cost_date
cost_amount
impression_count
click_count
form_count
leads_count
remark
created_time
updated_time
created_by
updated_by
deleted
```

---

## 12. 日汇总表设计

### 12.1 销售日汇总 dws_sales_daily

字段：

```text
id
stat_date
dept_id
dept_name
sales_user_id
sales_user_name
channel_id
channel_name
product_id
product_name
order_count
paid_order_count
sales_amount
pay_amount
refund_amount
actual_amount
avg_order_amount
refund_rate
created_time
updated_time
deleted
```

### 12.2 订单日汇总 dws_order_daily

字段：

```text
id
stat_date
dept_id
sales_user_id
channel_id
product_id
order_count
paid_count
unpaid_count
cancel_count
refund_count
partial_refund_count
wechat_pay_amount
alipay_pay_amount
bank_pay_amount
public_transfer_amount
cash_pay_amount
created_time
updated_time
deleted
```

### 12.3 线索日汇总 dws_lead_daily

字段：

```text
id
stat_date
dept_id
sales_user_id
channel_id
product_id
lead_count
valid_lead_count
invalid_lead_count
duplicate_lead_count
converted_lead_count
high_intention_count
middle_intention_count
low_intention_count
no_intention_count
avg_first_contact_minutes
created_time
updated_time
deleted
```

### 12.4 客户日汇总 dws_customer_daily

字段：

```text
id
stat_date
dept_id
sales_user_id
channel_id
product_id
customer_count
new_customer_count
deal_customer_count
lost_customer_count
invalid_customer_count
repeat_customer_count
avg_follow_count
avg_deal_cycle_days
created_time
updated_time
deleted
```

### 12.5 渠道日汇总 dws_channel_daily

字段：

```text
id
stat_date
channel_id
channel_name
channel_type
dept_id
sales_user_id
product_id
lead_count
valid_lead_count
customer_count
deal_customer_count
order_count
paid_order_count
sales_amount
actual_amount
refund_amount
cost_amount
lead_cost
deal_cost
roi
lead_convert_rate
customer_deal_rate
created_time
updated_time
deleted
```

### 12.6 课程产品日汇总 dws_product_daily

字段：

```text
id
stat_date
product_id
product_name
product_category
subject_type
dept_id
sales_user_id
channel_id
lead_count
customer_count
deal_customer_count
order_count
sales_amount
actual_amount
refund_amount
avg_order_amount
refund_rate
created_time
updated_time
deleted
```

### 12.7 团队日汇总 dws_team_daily

字段：

```text
id
stat_date
dept_id
dept_name
sales_user_id
sales_user_name
lead_count
customer_count
deal_customer_count
order_count
sales_amount
actual_amount
refund_amount
avg_order_amount
lead_convert_rate
customer_deal_rate
created_time
updated_time
deleted
```

### 12.8 地域日汇总 dws_region_daily

字段：

```text
id
stat_date
province
city
channel_id
product_id
dept_id
sales_user_id
lead_count
customer_count
order_count
sales_amount
actual_amount
created_time
updated_time
deleted
```

---

## 13. 数据统计模块总菜单

前端菜单需要非常细化，形成复杂数据分析平台。

```text
数据驾驶舱
├── 经营总览
├── 今日实时看板
├── 管理层驾驶舱
├── 大屏展示
└── 核心指标监控

销售分析
├── 销售概览
├── 销售趋势分析
├── 销售人员排行
├── 部门业绩排行
├── 销售明细分析
├── 支付方式分析
├── 客单价分析
├── 退款影响分析
└── 销售目标完成度

订单分析
├── 订单概览
├── 订单趋势
├── 订单状态分布
├── 支付状态分布
├── 支付方式分布
├── 订单金额区间
├── 订单明细
└── 订单异常分析

线索分析
├── 线索概览
├── 线索来源分析
├── 线索趋势分析
├── 线索意向等级
├── 线索有效性分析
├── 线索重复分析
├── 线索转化分析
├── 首次响应时长
└── 线索明细

客户分析
├── 客户概览
├── 客户增长分析
├── 客户来源分析
├── 客户成交分析
├── 客户流失分析
├── 客户地域分析
├── 客户价值分层
├── 客户复购分析
└── 客户明细

渠道分析
├── 渠道概览
├── 渠道来源排行
├── 渠道转化漏斗
├── 渠道成本分析
├── 渠道 ROI 分析
├── 渠道趋势分析
├── 渠道对比分析
├── 渠道质量分析
└── 渠道明细

课程产品分析
├── 课程概览
├── 课程销售排行
├── 课程订单排行
├── 课程渠道分布
├── 课程退款分析
├── 课程客单价分析
├── 课程转化分析
└── 课程明细

团队分析
├── 团队概览
├── 团队业绩排行
├── 团队趋势对比
├── 销售个人画像
├── 新老销售对比
├── 部门贡献分析
└── 团队明细

地域分析
├── 地域销售热力图
├── 省份排行
├── 城市排行
├── 地域渠道分布
├── 地域课程偏好
└── 地域明细

转化漏斗
├── 总体转化漏斗
├── 渠道转化漏斗
├── 课程转化漏斗
├── 销售转化漏斗
├── 部门转化漏斗
└── 漏斗对比分析

退款分析
├── 退款概览
├── 退款趋势
├── 退款原因分布
├── 课程退款排行
├── 渠道退款排行
├── 销售退款排行
└── 退款明细

目标与预算
├── 销售目标配置
├── 部门目标配置
├── 渠道预算配置
├── 目标完成度
├── 预算消耗分析
└── 目标预警

报表中心
├── 经营日报
├── 销售日报
├── 渠道日报
├── 课程日报
├── 退款日报
├── 月度经营报表
├── 自定义报表
└── 导出记录

指标中心
├── 指标字典
├── 指标口径说明
├── 指标分类管理
├── 看板指标配置
└── 指标异常监控

数据中心
├── 数据源管理
├── Excel 导入
├── 导入任务
├── 数据质量监控
├── 数据清洗记录
├── 汇总任务记录
└── 数据同步日志

系统管理
├── 用户管理
├── 角色管理
├── 菜单权限
├── 部门管理
├── 数据权限
├── 字典管理
├── 操作日志
└── 登录日志
```

---

## 14. 通用筛选器设计

所有分析页面都需要根据模块支持以下筛选项：

```text
时间范围
时间粒度：日 / 周 / 月 / 季度 / 年
渠道
渠道类型
课程产品
课程分类
销售人员
部门
地区：省 / 市
订单状态
支付状态
支付方式
线索状态
客户状态
意向等级
金额区间
是否退款
是否成交
同比 / 环比开关
```

前端要求：

1. 筛选区支持展开和收起。
2. 默认最近 30 天。
3. 支持快捷时间：今日、昨日、近 7 天、近 30 天、本月、上月、本季度、今年。
4. 筛选条件变更后可自动刷新，也要保留手动查询按钮。
5. 销售人员和部门筛选必须受数据权限影响。
6. 普通销售登录时销售人员固定为自己。
7. 管理员可筛选所有部门和销售。

---

## 15. 经营总览模块

### 15.1 核心指标

```text
销售额
实收金额
退款金额
订单数
成交订单数
新增线索数
有效线索数
新增客户数
成交客户数
客户总数
客单价
退款率
线索转客户率
客户成交率
渠道投入金额
线索成本
成交成本
ROI
目标完成率
同比增长率
环比增长率
```

### 15.2 图表

```text
销售额趋势折线图
实收金额趋势折线图
订单数趋势柱状图
新增线索趋势折线图
新增客户趋势折线图
转化漏斗图
渠道销售占比饼图
课程销售占比饼图
部门业绩排行条形图
销售人员业绩排行条形图
地域销售热力图
```

### 15.3 接口

```text
GET /api/analysis/dashboard/summary
GET /api/analysis/dashboard/trend/sales
GET /api/analysis/dashboard/trend/order
GET /api/analysis/dashboard/trend/lead
GET /api/analysis/dashboard/trend/customer
GET /api/analysis/dashboard/funnel
GET /api/analysis/dashboard/ranking/channel
GET /api/analysis/dashboard/ranking/product
GET /api/analysis/dashboard/ranking/dept
GET /api/analysis/dashboard/ranking/user
GET /api/analysis/dashboard/region-map
```

---

## 16. 今日实时看板

用于查看当天实时数据。

### 16.1 指标

```text
今日销售额
今日实收金额
今日订单数
今日退款金额
今日新增线索
今日新增客户
今日成交客户
今日渠道成本
今日 ROI
今日最高销售人员
今日最高渠道
今日最高课程
```

### 16.2 图表

```text
小时级销售趋势
小时级订单趋势
小时级线索趋势
今日销售人员排行
今日渠道排行
今日课程排行
```

### 16.3 接口

```text
GET /api/analysis/realtime/summary
GET /api/analysis/realtime/hourly-sales
GET /api/analysis/realtime/hourly-orders
GET /api/analysis/realtime/hourly-leads
GET /api/analysis/realtime/user-ranking
GET /api/analysis/realtime/channel-ranking
GET /api/analysis/realtime/product-ranking
```

缓存 TTL 建议 1 到 5 分钟。

---

## 17. 销售分析模块

### 17.1 指标

```text
销售额
实收金额
退款金额
订单数
成交订单数
客单价
退款率
支付转化率
同比增长
环比增长
目标完成率
人均销售额
```

### 17.2 子页面

```text
销售概览
销售趋势分析
销售人员排行
部门业绩排行
销售明细分析
支付方式分析
客单价分析
退款影响分析
销售目标完成度
```

### 17.3 明细表字段

```text
订单编号
客户姓名
手机号
渠道
课程产品
销售人员
部门
订单金额
优惠金额
支付金额
退款金额
实收金额
订单状态
支付状态
支付方式
下单时间
支付时间
退款时间
```

### 17.4 接口

```text
GET /api/analysis/sales/summary
GET /api/analysis/sales/trend
GET /api/analysis/sales/user-ranking
GET /api/analysis/sales/dept-ranking
GET /api/analysis/sales/pay-method-distribution
GET /api/analysis/sales/amount-range-distribution
GET /api/analysis/sales/refund-impact
GET /api/analysis/sales/target-completion
GET /api/analysis/sales/list
GET /api/analysis/sales/export
```

---

## 18. 订单分析模块

### 18.1 指标

```text
订单总数
待支付订单数
已支付订单数
已取消订单数
已退款订单数
部分退款订单数
订单金额
支付金额
退款金额
实收金额
平均订单金额
订单支付率
取消率
退款率
```

### 18.2 图表

```text
订单趋势
订单状态分布
支付状态分布
支付方式分布
订单金额区间分布
订单取消趋势
订单退款趋势
```

### 18.3 接口

```text
GET /api/analysis/orders/summary
GET /api/analysis/orders/trend
GET /api/analysis/orders/status-distribution
GET /api/analysis/orders/pay-status-distribution
GET /api/analysis/orders/pay-method-distribution
GET /api/analysis/orders/amount-range-distribution
GET /api/analysis/orders/cancel-trend
GET /api/analysis/orders/refund-trend
GET /api/analysis/orders/list
GET /api/analysis/orders/export
```

---

## 19. 线索分析模块

说明：只做线索统计，不做线索流转。

### 19.1 指标

```text
新增线索数
有效线索数
无效线索数
重复线索数
已转客户线索数
高意向线索数
中意向线索数
低意向线索数
线索有效率
线索重复率
线索转客户率
平均首次响应时长
```

### 19.2 图表

```text
线索新增趋势
线索来源分布
线索渠道排行
线索状态分布
意向等级分布
线索地域分布
销售人员线索排行
部门线索排行
首次响应时长分布
```

### 19.3 接口

```text
GET /api/analysis/leads/summary
GET /api/analysis/leads/trend
GET /api/analysis/leads/channel-distribution
GET /api/analysis/leads/channel-ranking
GET /api/analysis/leads/status-distribution
GET /api/analysis/leads/intention-distribution
GET /api/analysis/leads/region-distribution
GET /api/analysis/leads/user-ranking
GET /api/analysis/leads/dept-ranking
GET /api/analysis/leads/first-response-distribution
GET /api/analysis/leads/list
GET /api/analysis/leads/export
```

---

## 20. 客户分析模块

说明：只做客户统计，不做客户跟进流程。

### 20.1 指标

```text
客户总数
新增客户数
成交客户数
流失客户数
无效客户数
高价值客户数
复购客户数
客户成交率
客户流失率
客户复购率
平均成交周期
人均客户数
```

### 20.2 图表

```text
客户增长趋势
客户来源分布
客户状态分布
客户等级分布
客户意向等级分布
客户地域分布
客户成交趋势
客户价值分层
销售人员客户排行
部门客户排行
```

### 20.3 接口

```text
GET /api/analysis/customers/summary
GET /api/analysis/customers/trend
GET /api/analysis/customers/channel-distribution
GET /api/analysis/customers/status-distribution
GET /api/analysis/customers/level-distribution
GET /api/analysis/customers/intention-distribution
GET /api/analysis/customers/region-distribution
GET /api/analysis/customers/deal-trend
GET /api/analysis/customers/value-segmentation
GET /api/analysis/customers/user-ranking
GET /api/analysis/customers/dept-ranking
GET /api/analysis/customers/list
GET /api/analysis/customers/export
```

---

## 21. 渠道分析模块

### 21.1 指标

```text
渠道数
渠道成本
曝光量
点击量
表单数
线索数
有效线索数
客户数
成交客户数
订单数
销售额
实收金额
退款金额
点击率
表单转化率
线索成本
客户成本
成交成本
客单价
线索转客户率
客户成交率
ROI
```

### 21.2 图表

```text
渠道销售排行
渠道线索排行
渠道客户排行
渠道 ROI 排行
渠道成本趋势
渠道销售趋势
渠道转化漏斗
渠道类型分布
渠道质量矩阵
渠道对比雷达图
```

### 21.3 渠道质量矩阵

二维矩阵：

```text
X 轴：线索量 / 客户量
Y 轴：转化率 / ROI
气泡大小：销售额 / 实收金额
气泡颜色：渠道类型
```

### 21.4 接口

```text
GET /api/analysis/channels/summary
GET /api/analysis/channels/sales-ranking
GET /api/analysis/channels/lead-ranking
GET /api/analysis/channels/customer-ranking
GET /api/analysis/channels/roi-ranking
GET /api/analysis/channels/cost-trend
GET /api/analysis/channels/sales-trend
GET /api/analysis/channels/funnel
GET /api/analysis/channels/type-distribution
GET /api/analysis/channels/quality-matrix
GET /api/analysis/channels/compare
GET /api/analysis/channels/list
GET /api/analysis/channels/export
```

---

## 22. 课程产品分析模块

### 22.1 指标

```text
课程产品数
销售额
实收金额
退款金额
订单数
成交客户数
客单价
退款率
成交转化率
课程贡献率
```

### 22.2 图表

```text
课程销售排行
课程订单排行
课程客户排行
课程退款排行
课程销售趋势
课程渠道分布
课程销售人员排行
课程地域分布
课程客单价对比
```

### 22.3 接口

```text
GET /api/analysis/products/summary
GET /api/analysis/products/sales-ranking
GET /api/analysis/products/order-ranking
GET /api/analysis/products/customer-ranking
GET /api/analysis/products/refund-ranking
GET /api/analysis/products/sales-trend
GET /api/analysis/products/channel-distribution
GET /api/analysis/products/user-ranking
GET /api/analysis/products/region-distribution
GET /api/analysis/products/avg-order-compare
GET /api/analysis/products/list
GET /api/analysis/products/export
```

---

## 23. 团队分析模块

### 23.1 指标

```text
团队销售额
团队实收金额
团队订单数
团队线索数
团队客户数
团队成交客户数
人均销售额
人均订单数
人均客户数
团队目标完成率
团队退款率
团队转化率
```

### 23.2 图表

```text
部门业绩排行
销售人员业绩排行
团队趋势对比
销售个人画像雷达图
销售贡献占比
团队目标完成度
新老销售对比
```

### 23.3 接口

```text
GET /api/analysis/teams/summary
GET /api/analysis/teams/dept-ranking
GET /api/analysis/teams/user-ranking
GET /api/analysis/teams/trend-compare
GET /api/analysis/teams/user-profile
GET /api/analysis/teams/contribution
GET /api/analysis/teams/target-completion
GET /api/analysis/teams/new-old-user-compare
GET /api/analysis/teams/list
GET /api/analysis/teams/export
```

---

## 24. 地域分析模块

### 24.1 指标

```text
覆盖省份数
覆盖城市数
地域销售额
地域客户数
地域线索数
地域订单数
地域客单价
地域转化率
```

### 24.2 图表

```text
中国地图销售热力图
省份销售排行
城市销售排行
地域线索分布
地域客户分布
地域渠道偏好
地域课程偏好
```

### 24.3 接口

```text
GET /api/analysis/regions/summary
GET /api/analysis/regions/map
GET /api/analysis/regions/province-ranking
GET /api/analysis/regions/city-ranking
GET /api/analysis/regions/lead-distribution
GET /api/analysis/regions/customer-distribution
GET /api/analysis/regions/channel-preference
GET /api/analysis/regions/product-preference
GET /api/analysis/regions/list
GET /api/analysis/regions/export
```

---

## 25. 转化漏斗模块

### 25.1 总体漏斗

```text
曝光量
点击量
表单数
线索数
有效线索数
客户数
成交客户数
订单数
支付订单数
```

### 25.2 子漏斗

```text
渠道转化漏斗
课程转化漏斗
销售转化漏斗
部门转化漏斗
地域转化漏斗
```

### 25.3 接口

```text
GET /api/analysis/funnels/overall
GET /api/analysis/funnels/channel
GET /api/analysis/funnels/product
GET /api/analysis/funnels/user
GET /api/analysis/funnels/dept
GET /api/analysis/funnels/region
GET /api/analysis/funnels/compare
```

---

## 26. 退款分析模块

### 26.1 指标

```text
退款订单数
退款金额
退款率
部分退款订单数
全额退款订单数
平均退款金额
退款影响销售额
```

### 26.2 图表

```text
退款趋势
退款原因分布
课程退款排行
渠道退款排行
销售退款排行
部门退款排行
退款金额区间分布
```

### 26.3 接口

```text
GET /api/analysis/refunds/summary
GET /api/analysis/refunds/trend
GET /api/analysis/refunds/reason-distribution
GET /api/analysis/refunds/product-ranking
GET /api/analysis/refunds/channel-ranking
GET /api/analysis/refunds/user-ranking
GET /api/analysis/refunds/dept-ranking
GET /api/analysis/refunds/amount-range-distribution
GET /api/analysis/refunds/list
GET /api/analysis/refunds/export
```

---

## 27. 目标与预算模块

### 27.1 销售目标表 analysis_sales_target

字段：

```text
id
target_year
target_month
dept_id
dept_name
sales_user_id
sales_user_name
target_amount
target_order_count
target_customer_count
status
remark
created_time
updated_time
created_by
updated_by
deleted
```

### 27.2 渠道预算表 analysis_channel_budget

字段：

```text
id
budget_year
budget_month
channel_id
channel_name
budget_amount
expected_lead_count
expected_customer_count
expected_sales_amount
status
remark
created_time
updated_time
created_by
updated_by
deleted
```

### 27.3 指标

```text
销售目标
实际完成
完成率
目标差额
预算金额
已消耗预算
预算消耗率
预算剩余额度
ROI 目标达成率
```

### 27.4 接口

```text
GET /api/analysis/targets/sales/summary
GET /api/analysis/targets/sales/list
POST /api/analysis/targets/sales
PUT /api/analysis/targets/sales/{id}
DELETE /api/analysis/targets/sales/{id}
GET /api/analysis/targets/completion
GET /api/analysis/budgets/channel/summary
GET /api/analysis/budgets/channel/list
POST /api/analysis/budgets/channel
PUT /api/analysis/budgets/channel/{id}
DELETE /api/analysis/budgets/channel/{id}
```

---

## 28. 报表中心模块

### 28.1 报表类型

```text
经营日报
销售日报
渠道日报
课程日报
退款日报
团队日报
经营周报
经营月报
渠道 ROI 月报
课程销售月报
自定义报表
```

### 28.2 报表功能

```text
查看报表
筛选报表
导出 Excel
导出 PDF，可选
保存报表条件
复制报表配置
报表生成记录
报表下载记录
```

### 28.3 报表配置表 analysis_report_config

字段：

```text
id
report_code
report_name
report_type
metric_codes
dimension_codes
filter_config
sort_config
status
created_time
updated_time
created_by
updated_by
deleted
```

### 28.4 报表生成记录 analysis_report_task

字段：

```text
id
task_no
report_id
report_name
file_name
file_url
status
start_time
finish_time
error_message
created_time
updated_time
created_by
updated_by
deleted
```

### 28.5 接口

```text
GET /api/reports/configs
POST /api/reports/configs
PUT /api/reports/configs/{id}
DELETE /api/reports/configs/{id}
POST /api/reports/generate
GET /api/reports/tasks
GET /api/reports/tasks/{id}
GET /api/reports/tasks/{id}/download
```

---

## 29. 指标中心模块

### 29.1 功能

```text
指标字典管理
指标口径说明
指标分类管理
看板指标配置
指标展示顺序
指标单位配置
指标权限配置
指标异常监控
```

### 29.2 指标分类

```text
销售指标
订单指标
线索指标
客户指标
渠道指标
课程指标
团队指标
地域指标
退款指标
ROI 指标
目标指标
```

### 29.3 接口

```text
GET /api/metrics
POST /api/metrics
PUT /api/metrics/{id}
DELETE /api/metrics/{id}
GET /api/metrics/categories
GET /api/metrics/dashboard-config
PUT /api/metrics/dashboard-config
GET /api/metrics/abnormal
```

---

## 30. 数据中心模块

### 30.1 数据源管理

支持：

```text
Excel 导入
手动录入
数据库同步，预留
API 同步，预留
```

### 30.2 导入类型

```text
线索数据导入
客户数据导入
订单数据导入
支付数据导入
退款数据导入
渠道成本导入
课程产品导入
销售目标导入
渠道预算导入
```

### 30.3 导入任务表 data_import_task

字段：

```text
id
task_no
import_type
file_name
file_url
total_count
success_count
fail_count
duplicate_count
status
error_file_url
operator_id
operator_name
started_time
finished_time
error_message
created_time
updated_time
created_by
updated_by
deleted
```

### 30.4 导入错误表 data_import_error

字段：

```text
id
task_id
row_num
column_name
error_message
raw_data
created_time
created_by
deleted
```

### 30.5 接口

```text
GET /api/data/import/template
POST /api/data/import/upload
GET /api/data/import/tasks
GET /api/data/import/tasks/{id}
GET /api/data/import/tasks/{id}/errors
GET /api/data/import/tasks/{id}/error-file
POST /api/data/import/tasks/{id}/retry
```

要求：

1. EasyExcel 实现。
2. 单次导入默认最多 5000 行。
3. 超过限制需要提示。
4. 每行失败必须记录原因。
5. 支持错误文件下载。
6. 导入完成后触发汇总表刷新或标记待刷新。
7. 导入操作必须记录操作日志。

---

## 31. 数据质量监控

### 31.1 检查项

```text
手机号为空
手机号格式错误
渠道缺失
课程缺失
销售人员缺失
部门缺失
订单金额小于 0
实收金额小于 0
退款金额大于支付金额
支付时间早于下单时间
重复订单号
重复线索手机号
重复客户手机号
无效状态值
维度表缺失
```

### 31.2 数据质量表 data_quality_issue

字段：

```text
id
issue_no
issue_type
issue_level
source_table
source_id
field_name
issue_desc
fix_status
fix_time
created_time
updated_time
created_by
updated_by
deleted
```

### 31.3 接口

```text
GET /api/data/quality/summary
GET /api/data/quality/issues
POST /api/data/quality/check
POST /api/data/quality/issues/{id}/ignore
POST /api/data/quality/issues/{id}/fixed
```

---

## 32. 统计口径

### 32.1 销售额

```text
销售额 = 已支付订单 pay_amount 合计
```

条件：

```text
order_status in (2, 5)
pay_status in (1, 2)
deleted = 0
```

### 32.2 实收金额

```text
实收金额 = pay_amount - refund_amount
```

### 32.3 退款金额

```text
退款金额 = refund_amount 合计
```

### 32.4 成交订单数

```text
成交订单数 = 已支付订单数 + 部分退款订单数
```

### 32.5 客单价

```text
客单价 = 实收金额 / 成交订单数
```

### 32.6 线索有效率

```text
线索有效率 = 有效线索数 / 线索总数
```

### 32.7 线索转客户率

```text
线索转客户率 = 已转客户线索数 / 有效线索数
```

### 32.8 客户成交率

```text
客户成交率 = 成交客户数 / 新增客户数
```

### 32.9 退款率

```text
退款率 = 退款金额 / 支付金额
```

### 32.10 ROI

```text
ROI = 实收金额 / 渠道成本
```

### 32.11 线索成本

```text
线索成本 = 渠道成本 / 新增线索数
```

### 32.12 成交成本

```text
成交成本 = 渠道成本 / 成交客户数
```

### 32.13 同比

```text
同比 = 本期值 / 去年同期值 - 1
```

### 32.14 环比

```text
环比 = 本期值 / 上一周期值 - 1
```

### 32.15 除数为 0

所有比例类指标，除数为 0 时返回 0。

---

## 33. 时间口径

```text
销售分析：pay_time
订单分析：order_time
线索分析：created_time
客户分析：created_time / deal_time
渠道成本：cost_date
退款分析：refund_time
目标分析：target_year + target_month
```

要求：

1. 默认最近 30 天。
2. startDate 自动转为 00:00:00。
3. endDate 自动转为 23:59:59。
4. 开始时间不能大于结束时间。
5. 支持日、周、月、季度、年粒度。

---

## 34. 统一 Query 设计

```java
public class AnalysisQuery {
    private LocalDate startDate;
    private LocalDate endDate;
    private String timeGranularity; // DAY/WEEK/MONTH/QUARTER/YEAR
    private Long channelId;
    private Integer channelType;
    private Long productId;
    private String productCategory;
    private Long salesUserId;
    private Long deptId;
    private String province;
    private String city;
    private Integer orderStatus;
    private Integer payStatus;
    private Integer payMethod;
    private Integer leadStatus;
    private Integer customerStatus;
    private String intentionLevel;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private Boolean includeCompare;
    private Integer pageNum;
    private Integer pageSize;
}
```

默认值：

```text
pageNum = 1
pageSize = 10
pageSize 最大 100
startDate/endDate 为空时默认最近 30 天
```

---

## 35. 统一返回模型

趋势数据：

```json
[
  {
    "date": "2026-03-01",
    "value": 12000,
    "compareValue": 10000,
    "yearOnYearRate": 12.5,
    "monthOnMonthRate": 8.2
  }
]
```

排行数据：

```json
[
  {
    "name": "张三",
    "value": 98000,
    "count": 32,
    "rate": 12.5
  }
]
```

分布数据：

```json
[
  {
    "name": "抖音",
    "value": 120,
    "rate": 35.5
  }
]
```

漏斗数据：

```json
[
  {
    "name": "新增线索",
    "value": 1000,
    "rate": 100
  },
  {
    "name": "有效线索",
    "value": 800,
    "rate": 80
  }
]
```

指标卡片：

```json
{
  "metricCode": "actual_amount",
  "metricName": "实收金额",
  "value": 128000.00,
  "unit": "元",
  "yearOnYearRate": 12.5,
  "monthOnMonthRate": 8.2,
  "trend": "UP"
}
```

---

## 36. Redis 缓存设计

### 36.1 需要缓存

```text
经营总览 summary
今日实时 summary
趋势图数据
排行数据
漏斗数据
渠道 ROI 数据
产品排行数据
部门排行数据
销售人员排行数据
```

### 36.2 不缓存

```text
明细分页列表
导出接口
权限数据
敏感字段明细
导入任务实时状态
```

### 36.3 Key 设计

必须包含：

```text
接口模块
当前用户 ID
角色 ID
data_scope
部门范围
时间范围
时间粒度
渠道 ID
课程 ID
销售人员 ID
部门 ID
地区
```

示例：

```text
analysis:sales:summary:user:1001:scope:2:depts:10,11:start:2026-03-01:end:2026-03-31:granularity:DAY:channel:all:product:all
```

要求：

1. TTL 5 到 30 分钟。
2. 今日实时看板 TTL 1 到 5 分钟。
3. Redis 异常不能影响数据库查询。
4. 缓存写入失败只记录日志。
5. 导入数据后应清理相关缓存或标记汇总任务刷新。
6. 不能让不同权限用户共用同一个缓存结果。

---

## 37. 汇总任务设计

### 37.1 任务类型

```text
每日销售汇总
每日订单汇总
每日线索汇总
每日客户汇总
每日渠道汇总
每日课程汇总
每日团队汇总
每日地域汇总
日报生成任务
缓存预热任务
数据质量检查任务
```

### 37.2 任务记录表 data_job_log

字段：

```text
id
job_name
job_type
business_date
start_time
end_time
status
success_count
fail_count
error_message
created_time
updated_time
deleted
```

### 37.3 要求

1. 支持手动重跑某一天汇总。
2. 支持按日期范围重跑。
3. 重跑前可先删除该日期汇总数据再重新生成。
4. 任务失败要记录错误原因。
5. 汇总任务不能影响正常查询。

---

## 38. Excel 导入导出

### 38.1 导入

支持：

```text
线索数据导入
客户数据导入
订单数据导入
支付数据导入
退款数据导入
渠道成本导入
课程产品导入
销售目标导入
渠道预算导入
```

要求：

1. 使用 EasyExcel。
2. 单次默认限制 5000 行。
3. 支持下载模板。
4. 导入前校验字段。
5. 导入失败记录行号和原因。
6. 失败数据可下载错误文件。
7. 导入成功后写入 ODS 和 DWD。
8. 导入完成后触发汇总任务或标记待刷新。
9. 导入必须记录操作日志。
10. 普通销售不能导入别人名下的数据。

### 38.2 导出

支持：

```text
销售明细导出
订单明细导出
线索明细导出
客户明细导出
渠道分析导出
课程产品分析导出
团队分析导出
地域分析导出
退款明细导出
日报导出
月报导出
```

要求：

1. 使用 EasyExcel。
2. 中文表头。
3. 根据权限过滤数据。
4. 敏感字段根据权限脱敏。
5. 数据为空也导出表头。
6. 超过 50000 行建议生成异步导出任务。
7. 导出必须记录操作日志。
8. 无导出权限后端直接拒绝。

---

## 39. 数据脱敏

敏感字段：

```text
手机号
微信号
邮箱
身份证号，如后续出现
```

手机号脱敏：

```text
13812345678 -> 138****5678
```

要求：

1. 后端脱敏，不要前端脱敏。
2. 有 `data:sensitive:phone:view` 权限才返回完整手机号。
3. 导出时也要脱敏。
4. 操作日志不要记录完整手机号。
5. Redis 不缓存敏感明细。

---

## 40. 操作日志

需要记录：

```text
登录
退出
查看看板
导出报表
导入数据
下载模板
下载错误文件
修改指标
修改目标
修改预算
修改角色
修改权限
修改数据权限
手动执行汇总任务
手动清理缓存
```

表：sys_operation_log

字段：

```text
id
module_name
operation_type
operation_name
request_method
request_uri
request_params
response_code
response_message
operator_id
operator_name
operator_ip
cost_time
status
error_message
created_time
deleted
```

要求：

1. 使用 AOP 注解。
2. 导入导出必须记录。
3. 权限修改必须记录。
4. 异常也要记录。
5. 敏感参数脱敏后记录。

---

## 41. 前端页面组件要求

基于 Art Design Pro 新增业务组件。

建议组件：

```text
AnalysisFilterPanel.vue
MetricCard.vue
MetricCardGroup.vue
ChartCard.vue
TrendLineChart.vue
BarRankingChart.vue
PieDistributionChart.vue
FunnelChart.vue
MapHeatChart.vue
RadarCompareChart.vue
GaugeProgressChart.vue
DataTablePanel.vue
ExportButton.vue
CompareTag.vue
EmptyChart.vue
```

要求：

1. 图表组件统一封装。
2. ECharts 实例在组件卸载时销毁。
3. 图表支持窗口 resize。
4. 空数据展示 Empty。
5. loading 状态完整。
6. 接口异常显示错误提示。
7. 金额千分位格式化。
8. 百分比保留两位小数。
9. 同比环比使用上升/下降标识。
10. 暗色模式下图表颜色要适配。

---

## 42. API 文件要求

前端 API 文件建议：

```text
src/api/analysis/dashboard.ts
src/api/analysis/realtime.ts
src/api/analysis/sales.ts
src/api/analysis/orders.ts
src/api/analysis/leads.ts
src/api/analysis/customers.ts
src/api/analysis/channels.ts
src/api/analysis/products.ts
src/api/analysis/teams.ts
src/api/analysis/regions.ts
src/api/analysis/funnels.ts
src/api/analysis/refunds.ts
src/api/analysis/targets.ts
src/api/analysis/reports.ts
src/api/analysis/metrics.ts
src/api/data/import.ts
src/api/data/quality.ts
src/api/system/permission.ts
```

---

## 43. 后端接口权限编码

示例：

```text
analysis:dashboard:view
analysis:realtime:view
analysis:sales:view
analysis:sales:export
analysis:orders:view
analysis:orders:export
analysis:leads:view
analysis:leads:export
analysis:customers:view
analysis:customers:export
analysis:channels:view
analysis:channels:export
analysis:products:view
analysis:products:export
analysis:teams:view
analysis:teams:export
analysis:regions:view
analysis:regions:export
analysis:funnels:view
analysis:refunds:view
analysis:refunds:export
analysis:targets:view
analysis:targets:edit
analysis:reports:view
analysis:reports:export
analysis:metrics:view
analysis:metrics:edit
data:import:view
data:import:upload
data:import:error-download
data:quality:view
data:quality:check
data:sensitive:phone:view
```

接口示例：

```java
@PreAuthorize("@permission.hasPermission('analysis:sales:view')")
@GetMapping("/api/analysis/sales/summary")
public Result<SalesSummaryVO> summary(SalesAnalysisQuery query) {
    return Result.ok(salesAnalysisService.summary(query));
}
```

---

## 44. SQL 性能要求

本项目数据库为 **MySQL**，SQL 必须按 MySQL 8.x 优化。

1. 明细表必须加业务索引。
2. 汇总表必须加组合索引。
3. 趋势查询优先查 DWS 汇总表。
4. 明细列表才查 DWD 明细表。
5. 大范围统计不要实时扫明细大表。
6. 导出大数据量要分批查询。
7. 禁止 SELECT *。
8. 禁止在索引字段上做函数导致索引失效。
9. 时间范围必须传入。
10. 默认最多查最近 30 天。
11. 管理员查询全年数据时优先走汇总表。
12. 数据量大时预留 MySQL RANGE 分区表或按月归档方案。
13. 复杂条件查询要用 `EXPLAIN` 检查索引命中。
14. 避免大分页 `LIMIT 100000, 20`，导出或深分页使用游标式分页：`WHERE id > lastId ORDER BY id LIMIT pageSize`。
15. 排行榜、趋势图、占比图优先查汇总表，不要每次实时 JOIN 明细大表。
16. MySQL 事务只包裹必要写操作，导入大文件时分批提交。
17. 批量插入使用 batch insert，避免单行循环插入。
18. 对 DWD 明细表的写入、DWS 汇总表重算要有幂等逻辑。

### 44.1 关键索引示例

订单明细：

```sql
CREATE INDEX idx_order_pay_time ON dwd_order_detail(pay_time, deleted);
CREATE INDEX idx_order_dept_time ON dwd_order_detail(dept_id, pay_time, deleted);
CREATE INDEX idx_order_user_time ON dwd_order_detail(sales_user_id, pay_time, deleted);
CREATE INDEX idx_order_channel_time ON dwd_order_detail(channel_id, pay_time, deleted);
CREATE INDEX idx_order_product_time ON dwd_order_detail(product_id, pay_time, deleted);
```

线索明细：

```sql
CREATE INDEX idx_lead_created_time ON dwd_lead_detail(created_time, deleted);
CREATE INDEX idx_lead_dept_time ON dwd_lead_detail(dept_id, created_time, deleted);
CREATE INDEX idx_lead_user_time ON dwd_lead_detail(sales_user_id, created_time, deleted);
CREATE INDEX idx_lead_channel_time ON dwd_lead_detail(channel_id, created_time, deleted);
```

渠道日汇总：

```sql
CREATE INDEX idx_channel_daily_date ON dws_channel_daily(stat_date, deleted);
CREATE INDEX idx_channel_daily_channel_date ON dws_channel_daily(channel_id, stat_date, deleted);
CREATE INDEX idx_channel_daily_dept_date ON dws_channel_daily(dept_id, stat_date, deleted);
```

---

## 45. 异常和边界处理

必须处理：

1. 时间为空默认最近 30 天。
2. 开始时间大于结束时间返回参数错误。
3. 没有数据返回 0 或空数组。
4. 除数为 0 返回 0。
5. Redis 不可用不影响查询。
6. 导出为空仍导出表头。
7. 导入文件为空返回明确提示。
8. 导入字段缺失返回行号和原因。
9. 查询无权限数据返回空或权限错误。
10. 角色禁用后权限不能生效。
11. 菜单禁用后前端不展示。
12. 渠道停用后历史数据仍可统计。
13. 课程停用后历史数据仍可统计。
14. 订单金额不能小于 0。
15. 实收金额不能小于 0。
16. 退款金额不能大于支付金额。
17. pageSize 不能无限大。
18. 导出必须限制最大数量或走异步。
19. 所有金额保留两位小数。
20. 前端接口异常不能白屏。

---

## 46. 初始化数据

需要提供初始化 SQL：

### 46.1 角色

```text
ADMIN
BOSS
SALES_MANAGER
SALES
OPERATION
FINANCE
DATA_ANALYST
AUDITOR
```

### 46.2 部门

```text
总部
销售部
销售一组
销售二组
运营部
财务部
数据分析部
```

### 46.3 渠道

```text
抖音
小红书
百度搜索
Excel导入
电话咨询
表单留资
老客户转介绍
企微私域
朋友圈
线下活动
其他
```

### 46.4 课程产品

```text
消防工程师基础班
消防工程师强化班
消防工程师冲刺班
公务员考试基础班
公务员考试面试班
建造师通关班
教师资格精品班
```

### 46.5 指标字典

至少初始化：

```text
sales_amount         销售额
actual_amount        实收金额
refund_amount        退款金额
order_count          订单数
paid_order_count     成交订单数
lead_count           线索数
valid_lead_count     有效线索数
customer_count       客户数
deal_customer_count  成交客户数
avg_order_amount     客单价
refund_rate          退款率
lead_convert_rate    线索转客户率
customer_deal_rate   客户成交率
roi                  ROI
lead_cost            线索成本
deal_cost            成交成本
```

---

## 47. README 要求

生成 README，包含：

```text
项目简介
前端模板说明：Art Design Pro
技术栈
模块说明
菜单说明
数据库初始化
RBAC 权限说明
数据权限说明
数据分层说明
统计口径说明
导入导出说明
缓存说明
汇总任务说明
本地启动方式
前端启动方式
测试账号
主要接口列表
常见问题
```

---

## 48. 测试要求

### 48.1 权限测试

```text
管理员查看全部数据
管理层查看全部经营看板
销售主管查看本部门及下级部门数据
普通销售只能查看本人数据
运营人员查看渠道数据但手机号脱敏
财务人员查看订单金额和退款数据
无导出权限用户不能导出
无敏感字段权限用户不能查看完整手机号
```

### 48.2 指标测试

```text
已支付订单计入销售额
未支付订单不计入销售额
取消订单不计入销售额
部分退款按实收金额计算
全额退款实收为 0
退款率计算正确
ROI 计算正确
线索转客户率计算正确
客户成交率计算正确
除数为 0 返回 0
同比环比计算正确
```

### 48.3 导入测试

```text
正常导入线索数据
正常导入订单数据
手机号为空导入失败
渠道不存在导入失败
课程不存在导入失败
金额为负导入失败
重复订单号导入失败
错误文件可下载
导入任务状态正确
导入后汇总任务可刷新
```

### 48.4 前端测试

```text
所有菜单可访问
筛选条件生效
图表正常渲染
暗色模式图表正常
空数据不报错
接口异常有提示
分页正常
导出按钮按权限显示
普通销售无法切换到别人数据
```

---

## 49. 交付顺序

请按以下顺序执行：

1. 扫描现有项目结构。
2. 确认是否已有后端、前端、权限、统一返回、分页、日志。
3. 前端拉取或接入 Art Design Pro 模板。
4. 设计数据库 SQL。
5. 完成 RBAC 和数据权限基础能力。
6. 完成数据维度表和明细事实表。
7. 完成导入任务和数据质量模块。
8. 完成日汇总表和汇总任务。
9. 完成经营总览接口。
10. 完成销售、订单、线索、客户、渠道、课程、团队、地域、退款等分析接口。
11. 完成 Redis 缓存。
12. 完成 Excel 导入导出。
13. 完成操作日志。
14. 完成前端菜单、路由、页面和图表。
15. 完成报表中心和指标中心。
16. 补充初始化 SQL。
17. 补充 README。
18. 执行编译、自测和接口检查。
19. 输出最终修改说明。

---

## 50. 最终验收标准

最终需要达到：

1. 后端可启动。
2. 前端基于 Art Design Pro 可启动。
3. 数据库可初始化。
4. 登录后不同角色看到不同菜单。
5. 管理员可看全部数据。
6. 销售主管只能看本部门及下级部门数据。
7. 普通销售只能看本人数据。
8. 运营人员敏感信息脱敏。
9. 财务人员可看金额和退款分析。
10. 经营总览有完整指标和图表。
11. 今日实时看板可显示小时级趋势。
12. 销售分析可筛选、分页、导出。
13. 订单分析可筛选、分页、导出。
14. 线索分析只做统计，不做流转。
15. 客户分析只做统计，不做跟进流程。
16. 渠道分析可计算成本、ROI、转化漏斗。
17. 课程产品分析可展示销售排行和退款情况。
18. 团队分析可看部门和销售个人表现。
19. 地域分析可展示省市分布和热力图。
20. 退款分析可展示退款趋势和原因。
21. 报表中心可生成和导出报表。
22. 指标中心可维护指标口径。
23. 数据中心可导入数据并记录错误。
24. 数据质量监控可发现异常数据。
25. 所有导出接口都有权限控制。
26. 所有统计接口都有数据权限过滤。
27. Redis 异常不影响查询。
28. 大范围统计优先查汇总表。
29. 没有门店相关表、字段、菜单和接口。
30. README 说明完整。

---

## 51. 特别强调

1. 这个系统是复杂数据统计看板，不是 CRM 流程系统。
2. 不要实现线索分配、客户跟进、商机流转这些流程功能。
3. 允许存储线索、客户、订单等数据明细，但用途是统计分析。
4. 前端必须套用 Art Design Pro，不要自己重新写后台模板。
5. 模块要尽量细，页面要多，指标要全。
6. 后端要符合线上项目标准，不能只写几个简单 Controller。
7. 数据权限、导出权限、脱敏、缓存、日志、性能都必须考虑。
8. 统计口径要稳定，不能在不同页面出现不同算法。
9. 所有新增功能都要尽量保持可运行、可维护、可扩展。
