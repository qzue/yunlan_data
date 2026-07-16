# 云揽 · 经营数据统计看板平台

<p>
  <img src="https://img.shields.io/badge/Spring%20Boot-3.3-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Vue-3.5-4FC08D?logo=vuedotjs&logoColor=white" alt="Vue 3">
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white" alt="MySQL 8">
  <img src="https://img.shields.io/badge/ECharts-6.1-AA344D" alt="ECharts 6.1">
  <img src="https://img.shields.io/badge/License-MIT-blue" alt="MIT">
</p>

开箱即用的**企业经营数据统计看板平台**：数据分层（ODS/DWD/DIM/DWS/ADS）、RBAC + 行级数据权限、
Excel 导入导出、指标口径字典、经营大屏、13 个分析模块约 130 个接口、40+ 前端页面。

面向「销售型业务」的通用数据模型（线索 → 客户 → 订单 → 退款 + 渠道成本 ROI）。默认演示数据以课程销售为例；更换行业时，先修改前端术语配置，再按需调整示例数据和权限名称（见[二次开发](#二次开发)）。

> 只做数据统计分析，不做 CRM 流程（无线索分配/客户跟进/审批流）。

## 在线演示

访问 **[yl.qzue.art](https://yl.qzue.art)** 在线体验完整功能。

> 演示环境仅用于功能体验，请勿录入真实、敏感或生产业务数据。测试账号见下方[测试账号](#测试账号密码统一-admin123)。

## 界面预览

<table>
  <tr>
    <td align="center"><strong>登录页</strong></td>
    <td align="center"><strong>经营总览</strong></td>
  </tr>
  <tr>
    <td><img src="docs/images/screenshots/login.png" alt="云揽数据看板登录页"></td>
    <td><img src="docs/images/screenshots/overview.png" alt="云揽数据看板经营总览"></td>
  </tr>
  <tr>
    <td align="center"><strong>经营数据大屏</strong></td>
    <td align="center"><strong>指标字典</strong></td>
  </tr>
  <tr>
    <td><img src="docs/images/screenshots/bigscreen.png" alt="云揽经营数据大屏"></td>
    <td><img src="docs/images/screenshots/metrics.png" alt="云揽指标字典"></td>
  </tr>
</table>

## 功能特性

- **数据驾驶舱**：经营总览（20+ 核心指标 + 同比环比）、今日实时看板（小时级趋势）、全屏经营大屏
- **13 个分析模块**：销售 / 订单 / 线索 / 客户 / 渠道 ROI / 产品 / 团队 / 地域（中国地图热力）/ 转化漏斗 / 退款 / 目标预算 / 报表中心 / 指标中心
- **RBAC + 数据权限**：8 个内置角色；全部/本部门及下级/本部门/仅本人/自定义部门 5 级数据范围，SQL 层强制过滤，越权参数取交集
- **数据脱敏**：手机号后端列级脱敏，按 `data:sensitive:phone:view` 权限返回明文或掩码，导出同样受控
- **Excel 导入导出**：模板下载、行级校验（格式/维度存在性/双重判重）、错误文件回执、导入后自动重算汇总；明细导出游标分批
- **数据分层**：ODS 原始层（血缘可追溯到文件行号）→ DWD 明细 → DWS 日汇总（幂等重算）→ ADS 应用层，看板全部走汇总表
- **运维能力**：每日汇总定时任务 + 手动按日期重跑、数据质量扫描（3 组、11 类问题）、操作/登录日志审计
- **指标口径字典**：所有指标计算规则集中维护（`dim_metric`），全系统算法唯一

## 快速开始

### 方式一：Docker Compose（推荐）

```bash
# 下载或克隆本仓库后进入项目目录
cd yunlan_data
cp .env.example .env
# 编辑 .env：替换 MySQL、应用数据库、Redis 密码和 JWT_SECRET
# 仅在首次启动时填写 BOOTSTRAP_ADMIN_PASSWORD
docker compose up -d
```

生产基线不会创建固定密码账号。空库首次启动时，后端仅在显式设置
`BOOTSTRAP_ADMIN_PASSWORD`（至少 12 位）后创建管理员；创建成功后应清空该变量并重启后端。

需要本地演示账号和样例业务数据时，在全新的数据卷上显式叠加演示配置：

```bash
docker compose --env-file docker-compose.demo.env \
  -f docker-compose.yml -f docker-compose.demo.yml up -d
```

浏览器打开 `http://localhost:8081`。仅演示配置提供默认 `admin / admin123` 等测试账号。

> `docker-compose.demo.env` 和 `admin123` 仅供本机演示，禁止用于公网环境。

### 方式二：本地开发

环境要求：JDK 17、MySQL 8.x、Redis（可选，不可用自动降级）、Node 20.19+、pnpm 10.32.1。

```bash
# 1. 初始化数据库（客户端字符集必须 utf8mb4）
cd sql
for f in 0*.sql; do mysql -uroot -p --default-character-set=utf8mb4 < "$f"; done
# 仅本地演示需要：mysql -uroot -p --default-character-set=utf8mb4 < 10_demo_data.sql
```

为后端创建仅限 `yunlan` 数据库的应用账号。将下列密码与后续的 `DB_PASSWORD` 保持一致：

```sql
CREATE USER IF NOT EXISTS 'yunlan_app'@'localhost'
  IDENTIFIED BY 'your_strong_app_password_here';
GRANT ALL PRIVILEGES ON yunlan.* TO 'yunlan_app'@'localhost';
```

```bash
# 2. 使用独立应用账号并设置运行密钥后启动后端（:8080）
cd ../backend
export DB_USERNAME=yunlan_app
export DB_PASSWORD='your_strong_app_password_here'
export JWT_SECRET='your_random_jwt_secret_with_at_least_32_characters'
export BOOTSTRAP_ADMIN_PASSWORD='your_initial_admin_password_here'
export AUTH_COOKIE_SECURE=false
./mvnw spring-boot:run

# 3. 启动前端（:3006，代理 /api -> localhost:8080）
cd ../frontend
corepack enable
pnpm install --frozen-lockfile
pnpm dev
```

### 测试账号（密码统一 admin123）

| 账号 | 角色 | 数据权限 |
|---|---|---|
| admin | 系统管理员 | 全部 + 系统管理 |
| boss | 管理层 | 全部（只读分析） |
| manager1 | 销售主管 | 本部门及下级部门 |
| sales1 / sales2 | 销售人员 | 仅本人，无导出，手机号脱敏 |
| operation1 | 运营人员 | 渠道视角，手机号脱敏 |
| finance1 | 财务人员 | 金额与退款视角 |
| analyst1 | 数据分析师 | 全部 + 指标维护 + 数据中心 |
| auditor1 | 审计人员 | 只读 + 操作/登录日志 |

## 技术栈与架构

**后端** Spring Boot 3.3 / MyBatis-Plus / Spring Security(JWT) / Redis / EasyExcel ·
**前端** [Art Design Pro](https://github.com/Daymychen/art-design-pro)（Vue3 + TS + Vite + Element Plus + ECharts）

```text
Excel 导入 / API 同步(预留)
      ▼
ODS 原始层(7表) ── 血缘: 任务ID+行号+原始JSON
      ▼ 清洗
DWD 明细层(6表) ── 统一枚举口径 / 脱敏列 / 组合索引
      ▼ 每日汇总任务(幂等重算, 手动可重跑)
DWS 日汇总(10表) ── (日期×维度) 唯一键, 看板查询主力
      ▼
ADS 应用层(7表) ── 排行/ROI/大屏 JSON 快照
```

后端核心设计：

- `AnalysisEngine` 通用统计引擎：summary / 趋势 / 排行 / 分布四类查询配置化，
  表名与聚合表达式走白名单常量，用户输入仅通过参数绑定进入 SQL
- 数据权限：登录时按角色 data_scope 构建条件对象，Mapper 统一注入
  （`salesUserIds` 与 `deptIds` 同时存在为 AND 叠加；权限集合为空强制 `1=0`）
- 缓存：Key 携带权限摘要（不同权限绝不共享）、TTL 随机抖动防雪崩、
  Redis 异常自动降级直查、汇总重算后自动失效；Redis 锁与 MySQL advisory lock 双重防并发
- 认证：登录失败窗口限流、JWT 唯一令牌 ID + Redis 主动撤销、禁用账号实时失效
- 运维：Actuator 健康探针与 Prometheus 指标，容器使用非 root 运行用户

前端核心设计：

- 配置驱动分析页：`src/views/yunlan/boards.ts` 一份注册表同时生成菜单、路由与页面
  （筛选面板 + 指标卡 + 图表栅格 + 明细表格/导出），新增页面只需追加一段配置
- 菜单由后端 `/api/auth/menus` 授权路径过滤本地组件注册表，按钮级权限使用 `v-auth` 指令
- 中国地图 GeoJSON 本地化，不依赖任何 CDN

## 目录结构

```text
├── docker-compose.yml   一键启动（MySQL + Redis + 后端 + 前端 Nginx）
├── sql/                 00-09 生产基线；10 为显式演示数据；11 为分区预案
├── docs/                数据库/后端/前端设计文档
├── backend/             Spring Boot 后端（含 Dockerfile）
│   └── src/main/java/com/yunlan/
│       ├── common/      统一返回/安全/数据权限/缓存/导出/操作日志
│       ├── system/      认证/用户/角色/部门/菜单/日志
│       ├── analysis/    13 个分析模块 + 通用统计引擎(engine/)
│       ├── data/        Excel 导入/数据质量/汇总任务
│       └── task/        定时调度
└── frontend/            Art Design Pro 二次开发（含 Dockerfile + nginx.conf）
    └── src/
        ├── config/yunlan.ts        品牌与行业术语配置（换皮改这里）
        ├── views/yunlan/boards.ts  页面配置注册表（加页面改这里）
        ├── views/yunlan/           大屏/数据中心/系统管理等专用页
        └── components/yunlan/      筛选面板/指标卡/图表封装
```

## 二次开发

**换行业**：修改 `frontend/src/config/yunlan.ts` 的 `PRODUCT_TERM`（课程 → 商品/产品/SKU…）。数据模型本身是通用的（`dim_product`）。然后将 `sql/08_init_base.sql` 中的示例渠道与产品替换为你的业务数据，并检查 `sql/09_init_permission.sql` 中需要随行业调整的权限名称。

**换品牌**：`frontend/src/config/yunlan.ts` 的 `BRAND_NAME` + `frontend/src/config/index.ts`
的 `systemInfo.name`。

**加分析页面**：在 `boards.ts` 对应模块追加一段 `{ path, name, title, board: {...} }` 配置即可，
菜单、路由、页面自动生成；新指标先在 `dim_metric` 登记口径。

**改统计口径**：同步检查 `sql/04_dwd.sql` 的枚举与汇总逻辑、`dim_metric` 指标字典，以及 `AnalysisEngine` 中的聚合表达式常量，确保计算逻辑和页面说明一致。

## 生产部署检查清单

- [ ] 使用 `.env.example` 生成独立强密码：`MYSQL_ROOT_PASSWORD`、`DB_PASSWORD`、`REDIS_PASSWORD`、`JWT_SECRET`
- [ ] 设置 `DOMAIN` 并叠加 `docker-compose.production.yml`，确认只通过 HTTPS 域名访问
- [ ] 托管数据库启用 `DB_SSL_MODE=VERIFY_IDENTITY` 并配置可信 CA；生产域名使用精确 CORS 白名单
- [ ] 首个管理员创建后清空 `BOOTSTRAP_ADMIN_PASSWORD` 并重启后端
- [ ] 后端只使用 `yunlan_app` 等最小权限数据库账号，禁止使用 root
- [ ] 不要叠加 `docker-compose.demo.yml`，也不要执行 `sql/10_demo_data.sql`
- [ ] 通过 `/actuator/health/readiness` 接入负载均衡健康检查
- [ ] 配置 Prometheus 抓取、日志收集、备份告警与恢复演练
- [ ] 通过 cron/systemd timer 执行 `scripts/backup-mysql.sh`，设置 `AGE_RECIPIENT` 加密并异地复制
- [ ] 数据库结构升级只新增 Flyway 版本迁移，不修改已上线迁移
- [ ] 明细表超 500 万行时启用 `sql/11_partition_plan.sql` 按月分区
- [ ] 多实例部署：导入/导出文件接入对象存储，调度改用分布式调度器

低并发单机生产启动方式与备份恢复命令见 [生产运维手册](docs/06-生产运维手册.md)。

## 已知说明

- 页面切换动画依赖 requestAnimationFrame，浏览器后台标签页中会暂停（前台正常）
- JWT 登出撤销依赖 Redis；Redis 短暂不可用时当前实例保留本机撤销表，多实例环境应为 Redis 配置高可用
- Compose 适合本地和单机部署；生产高可用部署还需外部数据库、Redis、对象存储与集中式日志

## License

[MIT](LICENSE)。前端基于 [Art Design Pro](https://github.com/Daymychen/art-design-pro)（MIT）二次开发，
原始许可证保留于 `frontend/LICENSE`。
