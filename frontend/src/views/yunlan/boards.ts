import type { MetricDef } from '@/components/yunlan/MetricCardGroup.vue'
import type { ChartType } from '@/components/yunlan/chartOptions'
import { PRODUCT_TERM as P } from '@/config/yunlan'

/** 配置驱动分析页 */
export interface BoardChart {
  title: string
  type: ChartType
  api: string
  span?: number
  height?: string
  params?: Record<string, any>
}

export interface BoardTable {
  api: string
  columns: { prop: string; label: string; format?: string; width?: number }[]
  exportApi?: string
  exportAuth?: string
  paged?: boolean
}

export interface BoardConfig {
  filters?: string[]
  metricsApi?: string
  metrics?: MetricDef[]
  charts?: BoardChart[]
  table?: BoardTable
}

export interface BoardPage {
  path: string
  name: string
  title: string
  board?: BoardConfig
  /** 专用页面组件路径（覆盖通用 board） */
  component?: string
  /** 全屏页面（无侧边栏布局，如大屏） */
  fullPage?: boolean
}

export interface BoardModule {
  path: string
  name: string
  title: string
  icon: string
  roles: string[]
  pages: BoardPage[]
}

const ALL = [
  'ADMIN',
  'BOSS',
  'SALES_MANAGER',
  'SALES',
  'OPERATION',
  'FINANCE',
  'DATA_ANALYST',
  'AUDITOR'
]
const MGMT = ['ADMIN', 'BOSS', 'DATA_ANALYST']

// ===== 通用明细表列 =====
const ORDER_COLUMNS = [
  { prop: 'orderNo', label: '订单编号', width: 190 },
  { prop: 'customerName', label: '客户' },
  { prop: 'phone', label: '手机号', width: 120 },
  { prop: 'channelName', label: '渠道' },
  { prop: 'productName', label: `${P}产品`, width: 150 },
  { prop: 'salesUserName', label: '销售' },
  { prop: 'deptName', label: '部门' },
  { prop: 'payAmount', label: '支付金额', format: 'money' },
  { prop: 'refundAmount', label: '退款金额', format: 'money' },
  { prop: 'actualAmount', label: '实收金额', format: 'money' },
  { prop: 'orderStatus', label: '订单状态', format: 'orderStatus' },
  { prop: 'payMethod', label: '支付方式', format: 'payMethod' },
  { prop: 'payTime', label: '支付时间', format: 'datetime', width: 160 }
]

const SALES_METRICS: MetricDef[] = [
  { key: 'salesAmount', label: '销售额', format: 'money', unit: '元' },
  { key: 'actualAmount', label: '实收金额', format: 'money', unit: '元' },
  { key: 'refundAmount', label: '退款金额', format: 'money', unit: '元' },
  { key: 'orderCount', label: '订单数', format: 'int' },
  { key: 'paidOrderCount', label: '成交订单数', format: 'int' },
  { key: 'avgOrderAmount', label: '客单价', format: 'money', unit: '元' },
  { key: 'refundRate', label: '退款率', format: 'percent' }
]

// ===== 模块与页面 =====
export const boardModules: BoardModule[] = [
  {
    path: '/cockpit',
    name: 'Cockpit',
    title: '数据驾驶舱',
    icon: 'ri:dashboard-3-line',
    roles: ALL,
    pages: [
      {
        path: 'overview',
        name: 'CockpitOverview',
        title: '经营总览',
        board: {
          metricsApi: '/api/analysis/dashboard/summary',
          metrics: [
            ...SALES_METRICS,
            { key: 'leadCount', label: '新增线索', format: 'int' },
            { key: 'validLeadCount', label: '有效线索', format: 'int' },
            { key: 'newCustomerCount', label: '新增客户', format: 'int' },
            { key: 'dealCustomerCount', label: '成交客户', format: 'int' },
            { key: 'leadConvertRate', label: '线索转化率', format: 'percent' },
            { key: 'customerDealRate', label: '客户成交率', format: 'percent' },
            { key: 'channelCostAmount', label: '渠道投入', format: 'money', unit: '元' },
            { key: 'roi', label: 'ROI', format: 'decimal', unit: '倍' }
          ],
          charts: [
            { title: '销售额趋势', type: 'line', api: '/api/analysis/dashboard/trend/sales' },
            { title: '订单数趋势', type: 'bar', api: '/api/analysis/dashboard/trend/order' },
            { title: '新增线索趋势', type: 'line', api: '/api/analysis/dashboard/trend/lead' },
            { title: '新增客户趋势', type: 'line', api: '/api/analysis/dashboard/trend/customer' },
            { title: '转化漏斗', type: 'funnel', api: '/api/analysis/dashboard/funnel' },
            { title: '渠道销售占比', type: 'pie', api: '/api/analysis/dashboard/ranking/channel' },
            { title: `${P}销售占比`, type: 'pie', api: '/api/analysis/dashboard/ranking/product' },
            { title: '销售人员业绩排行', type: 'hbar', api: '/api/analysis/dashboard/ranking/user' }
          ]
        }
      },
      {
        path: 'realtime',
        name: 'CockpitRealtime',
        title: '今日实时看板',
        board: {
          filters: [],
          metricsApi: '/api/analysis/realtime/summary',
          metrics: [
            { key: 'salesAmount', label: '今日销售额', format: 'money', unit: '元' },
            { key: 'actualAmount', label: '今日实收', format: 'money', unit: '元' },
            { key: 'refundAmount', label: '今日退款', format: 'money', unit: '元' },
            { key: 'orderCount', label: '今日订单数', format: 'int' },
            { key: 'paidOrderCount', label: '今日成交订单', format: 'int' },
            { key: 'leadCount', label: '今日新增线索', format: 'int' },
            { key: 'newCustomerCount', label: '今日新增客户', format: 'int' },
            { key: 'dealCustomerCount', label: '今日成交客户', format: 'int' },
            { key: 'channelCostAmount', label: '今日渠道成本', format: 'money', unit: '元' },
            { key: 'roi', label: '今日 ROI', format: 'decimal', unit: '倍' }
          ],
          charts: [
            { title: '小时级销售趋势', type: 'line', api: '/api/analysis/realtime/hourly-sales' },
            { title: '小时级订单趋势', type: 'bar', api: '/api/analysis/realtime/hourly-orders' },
            { title: '小时级线索趋势', type: 'line', api: '/api/analysis/realtime/hourly-leads' },
            { title: '今日销售人员排行', type: 'hbar', api: '/api/analysis/realtime/user-ranking' },
            { title: '今日渠道排行', type: 'hbar', api: '/api/analysis/realtime/channel-ranking' },
            { title: `今日${P}排行`, type: 'hbar', api: '/api/analysis/realtime/product-ranking' }
          ]
        }
      },
      {
        path: 'bigscreen',
        name: 'CockpitBigscreen',
        title: '大屏展示',
        component: '/yunlan/bigscreen/index',
        fullPage: true
      }
    ]
  },
  {
    path: '/sales',
    name: 'Sales',
    title: '销售分析',
    icon: 'ri:line-chart-line',
    roles: ['ADMIN', 'BOSS', 'SALES_MANAGER', 'SALES', 'FINANCE', 'DATA_ANALYST'],
    pages: [
      {
        path: 'overview',
        name: 'SalesOverview',
        title: '销售概览',
        board: {
          metricsApi: '/api/analysis/sales/summary',
          metrics: SALES_METRICS,
          charts: [
            { title: '销售额趋势', type: 'line', api: '/api/analysis/sales/trend' },
            {
              title: '支付方式分布',
              type: 'pie',
              api: '/api/analysis/sales/pay-method-distribution'
            },
            { title: '销售人员排行', type: 'hbar', api: '/api/analysis/sales/user-ranking' },
            { title: '部门业绩排行', type: 'hbar', api: '/api/analysis/sales/dept-ranking' }
          ]
        }
      },
      {
        path: 'trend',
        name: 'SalesTrend',
        title: '销售趋势分析',
        board: {
          charts: [
            {
              title: '销售额趋势',
              type: 'line',
              api: '/api/analysis/sales/trend',
              span: 24,
              height: '420px'
            }
          ]
        }
      },
      {
        path: 'user-rank',
        name: 'SalesUserRank',
        title: '销售人员排行',
        board: {
          charts: [
            {
              title: '销售人员业绩排行',
              type: 'hbar',
              api: '/api/analysis/sales/user-ranking',
              span: 24,
              height: '460px'
            }
          ]
        }
      },
      {
        path: 'dept-rank',
        name: 'SalesDeptRank',
        title: '部门业绩排行',
        board: {
          charts: [
            {
              title: '部门业绩排行',
              type: 'hbar',
              api: '/api/analysis/sales/dept-ranking',
              span: 24,
              height: '460px'
            }
          ]
        }
      },
      {
        path: 'detail',
        name: 'SalesDetail',
        title: '销售明细分析',
        board: {
          table: {
            api: '/api/analysis/sales/list',
            columns: ORDER_COLUMNS,
            exportApi: '/api/analysis/sales/export',
            exportAuth: 'analysis:sales:export',
            paged: true
          }
        }
      }
    ]
  },
  {
    path: '/orders',
    name: 'Orders',
    title: '订单分析',
    icon: 'ri:file-list-3-line',
    roles: ['ADMIN', 'BOSS', 'SALES_MANAGER', 'SALES', 'FINANCE', 'DATA_ANALYST'],
    pages: [
      {
        path: 'overview',
        name: 'OrdersOverview',
        title: '订单概览',
        board: {
          metricsApi: '/api/analysis/orders/summary',
          metrics: [
            { key: 'orderCount', label: '订单总数', format: 'int' },
            { key: 'paidCount', label: '已支付', format: 'int' },
            { key: 'unpaidCount', label: '待支付', format: 'int' },
            { key: 'cancelCount', label: '已取消', format: 'int' },
            { key: 'refundCount', label: '全额退款', format: 'int' },
            { key: 'partialRefundCount', label: '部分退款', format: 'int' },
            { key: 'payAmount', label: '支付金额', format: 'money', unit: '元' },
            { key: 'actualAmount', label: '实收金额', format: 'money', unit: '元' },
            { key: 'avgOrderAmount', label: '平均订单金额', format: 'money', unit: '元' },
            { key: 'payRate', label: '订单支付率', format: 'percent' },
            { key: 'cancelRate', label: '取消率', format: 'percent' },
            { key: 'refundRate', label: '退款率', format: 'percent' }
          ],
          charts: [
            { title: '订单趋势', type: 'bar', api: '/api/analysis/orders/trend' },
            { title: '订单状态分布', type: 'pie', api: '/api/analysis/orders/status-distribution' },
            {
              title: '支付方式分布',
              type: 'pie',
              api: '/api/analysis/orders/pay-method-distribution'
            },
            {
              title: '订单金额区间',
              type: 'hbar',
              api: '/api/analysis/orders/amount-range-distribution'
            }
          ]
        }
      },
      {
        path: 'status',
        name: 'OrdersStatus',
        title: '订单状态分布',
        board: {
          charts: [
            { title: '订单状态分布', type: 'pie', api: '/api/analysis/orders/status-distribution' },
            {
              title: '支付状态分布',
              type: 'pie',
              api: '/api/analysis/orders/pay-status-distribution'
            },
            { title: '取消订单趋势', type: 'line', api: '/api/analysis/orders/cancel-trend' },
            { title: '退款订单趋势', type: 'line', api: '/api/analysis/orders/refund-trend' }
          ]
        }
      },
      {
        path: 'detail',
        name: 'OrdersDetail',
        title: '订单明细',
        board: {
          table: {
            api: '/api/analysis/orders/list',
            columns: ORDER_COLUMNS,
            exportApi: '/api/analysis/orders/export',
            exportAuth: 'analysis:orders:export',
            paged: true
          }
        }
      }
    ]
  },
  {
    path: '/leads',
    name: 'Leads',
    title: '线索分析',
    icon: 'ri:focus-2-line',
    roles: ['ADMIN', 'BOSS', 'SALES_MANAGER', 'SALES', 'OPERATION', 'DATA_ANALYST'],
    pages: [
      {
        path: 'overview',
        name: 'LeadsOverview',
        title: '线索概览',
        board: {
          metricsApi: '/api/analysis/leads/summary',
          metrics: [
            { key: 'leadCount', label: '新增线索', format: 'int' },
            { key: 'validLeadCount', label: '有效线索', format: 'int' },
            { key: 'invalidLeadCount', label: '无效线索', format: 'int' },
            { key: 'duplicateLeadCount', label: '重复线索', format: 'int' },
            { key: 'convertedLeadCount', label: '已转客户', format: 'int' },
            { key: 'validRate', label: '线索有效率', format: 'percent' },
            { key: 'convertRate', label: '线索转化率', format: 'percent' },
            { key: 'avgFirstContactMinutes', label: '平均首响', format: 'decimal', unit: '分钟' }
          ],
          charts: [
            { title: '线索新增趋势', type: 'line', api: '/api/analysis/leads/trend' },
            { title: '线索来源分布', type: 'pie', api: '/api/analysis/leads/channel-distribution' },
            {
              title: '意向等级分布',
              type: 'pie',
              api: '/api/analysis/leads/intention-distribution'
            },
            { title: '线索状态分布', type: 'pie', api: '/api/analysis/leads/status-distribution' },
            {
              title: '首次响应时长分布',
              type: 'hbar',
              api: '/api/analysis/leads/first-response-distribution'
            },
            { title: '线索地域分布', type: 'hbar', api: '/api/analysis/leads/region-distribution' }
          ]
        }
      },
      {
        path: 'ranking',
        name: 'LeadsRanking',
        title: '线索排行',
        board: {
          charts: [
            {
              title: '渠道线索排行',
              type: 'hbar',
              api: '/api/analysis/leads/channel-ranking',
              height: '400px'
            },
            {
              title: '销售人员线索排行',
              type: 'hbar',
              api: '/api/analysis/leads/user-ranking',
              height: '400px'
            },
            {
              title: '部门线索排行',
              type: 'hbar',
              api: '/api/analysis/leads/dept-ranking',
              height: '400px'
            }
          ]
        }
      },
      {
        path: 'detail',
        name: 'LeadsDetail',
        title: '线索明细',
        board: {
          table: {
            api: '/api/analysis/leads/list',
            columns: [
              { prop: 'leadNo', label: '线索编号', width: 180 },
              { prop: 'leadName', label: '姓名' },
              { prop: 'phone', label: '手机号', width: 120 },
              { prop: 'channelName', label: '渠道' },
              { prop: 'productName', label: `意向${P}`, width: 150 },
              { prop: 'salesUserName', label: '销售' },
              { prop: 'deptName', label: '部门' },
              { prop: 'leadStatus', label: '状态', format: 'leadStatus' },
              { prop: 'intentionLevel', label: '意向', format: 'intention' },
              { prop: 'isValid', label: '有效', format: 'yesNo' },
              { prop: 'isConverted', label: '已转化', format: 'yesNo' },
              { prop: 'sourceCreatedTime', label: '创建时间', format: 'datetime', width: 160 }
            ],
            exportApi: '/api/analysis/leads/export',
            exportAuth: 'analysis:leads:export',
            paged: true
          }
        }
      }
    ]
  },
  {
    path: '/customers',
    name: 'Customers',
    title: '客户分析',
    icon: 'ri:user-3-line',
    roles: ['ADMIN', 'BOSS', 'SALES_MANAGER', 'SALES', 'DATA_ANALYST'],
    pages: [
      {
        path: 'overview',
        name: 'CustomersOverview',
        title: '客户概览',
        board: {
          metricsApi: '/api/analysis/customers/summary',
          metrics: [
            { key: 'newCustomerCount', label: '新增客户', format: 'int' },
            { key: 'dealCustomerCount', label: '成交客户', format: 'int' },
            { key: 'lostCustomerCount', label: '流失客户', format: 'int' },
            { key: 'repeatCustomerCount', label: '复购客户', format: 'int' },
            { key: 'dealRate', label: '客户成交率', format: 'percent' },
            { key: 'lostRate', label: '客户流失率', format: 'percent' },
            { key: 'repeatRate', label: '客户复购率', format: 'percent' }
          ],
          charts: [
            { title: '客户增长趋势', type: 'line', api: '/api/analysis/customers/trend' },
            { title: '客户成交趋势', type: 'line', api: '/api/analysis/customers/deal-trend' },
            {
              title: '客户来源分布',
              type: 'pie',
              api: '/api/analysis/customers/channel-distribution'
            },
            {
              title: '客户状态分布',
              type: 'pie',
              api: '/api/analysis/customers/status-distribution'
            },
            {
              title: '客户等级分布',
              type: 'pie',
              api: '/api/analysis/customers/level-distribution'
            },
            {
              title: '客户价值分层',
              type: 'hbar',
              api: '/api/analysis/customers/value-segmentation'
            }
          ]
        }
      },
      {
        path: 'detail',
        name: 'CustomersDetail',
        title: '客户明细',
        board: {
          table: {
            api: '/api/analysis/customers/list',
            columns: [
              { prop: 'customerNo', label: '客户编号', width: 140 },
              { prop: 'customerName', label: '姓名' },
              { prop: 'phone', label: '手机号', width: 120 },
              { prop: 'channelName', label: '渠道' },
              { prop: 'productName', label: `意向${P}`, width: 150 },
              { prop: 'salesUserName', label: '销售' },
              { prop: 'customerStatus', label: '状态', format: 'customerStatus' },
              { prop: 'customerLevel', label: '等级', format: 'customerLevel' },
              { prop: 'isDeal', label: '成交', format: 'yesNo' },
              { prop: 'orderCount', label: '订单数', format: 'int' },
              { prop: 'totalPaidAmount', label: '累计支付', format: 'money' },
              { prop: 'sourceCreatedTime', label: '创建时间', format: 'datetime', width: 160 }
            ],
            exportApi: '/api/analysis/customers/export',
            exportAuth: 'analysis:customers:export',
            paged: true
          }
        }
      }
    ]
  },
  {
    path: '/channels',
    name: 'Channels',
    title: '渠道分析',
    icon: 'ri:share-forward-line',
    roles: ['ADMIN', 'BOSS', 'SALES_MANAGER', 'OPERATION', 'DATA_ANALYST'],
    pages: [
      {
        path: 'overview',
        name: 'ChannelsOverview',
        title: '渠道概览',
        board: {
          metricsApi: '/api/analysis/channels/summary',
          metrics: [
            { key: 'channelCount', label: '渠道数', format: 'int' },
            { key: 'costAmount', label: '渠道成本', format: 'money', unit: '元' },
            { key: 'leadCount', label: '线索数', format: 'int' },
            { key: 'customerCount', label: '客户数', format: 'int' },
            { key: 'dealCustomerCount', label: '成交客户', format: 'int' },
            { key: 'salesAmount', label: '销售额', format: 'money', unit: '元' },
            { key: 'actualAmount', label: '实收金额', format: 'money', unit: '元' },
            { key: 'leadCost', label: '线索成本', format: 'money', unit: '元' },
            { key: 'dealCost', label: '成交成本', format: 'money', unit: '元' },
            { key: 'roi', label: 'ROI', format: 'decimal', unit: '倍' }
          ],
          charts: [
            { title: '渠道销售排行', type: 'hbar', api: '/api/analysis/channels/sales-ranking' },
            { title: '渠道 ROI 排行', type: 'hbar', api: '/api/analysis/channels/roi-ranking' },
            { title: '渠道成本趋势', type: 'line', api: '/api/analysis/channels/cost-trend' },
            { title: '渠道销售趋势', type: 'line', api: '/api/analysis/channels/sales-trend' },
            { title: '渠道转化漏斗', type: 'funnel', api: '/api/analysis/channels/funnel' },
            { title: '渠道类型分布', type: 'pie', api: '/api/analysis/channels/type-distribution' }
          ]
        }
      },
      {
        path: 'compare',
        name: 'ChannelsCompare',
        title: '渠道对比分析',
        board: {
          table: {
            api: '/api/analysis/channels/list',
            columns: [
              { prop: 'channelName', label: '渠道' },
              { prop: 'costAmount', label: '成本', format: 'money' },
              { prop: 'leadCount', label: '线索数', format: 'int' },
              { prop: 'validLeadCount', label: '有效线索', format: 'int' },
              { prop: 'customerCount', label: '客户数', format: 'int' },
              { prop: 'dealCustomerCount', label: '成交客户', format: 'int' },
              { prop: 'orderCount', label: '订单数', format: 'int' },
              { prop: 'salesAmount', label: '销售额', format: 'money' },
              { prop: 'actualAmount', label: '实收金额', format: 'money' },
              { prop: 'leadCost', label: '线索成本', format: 'money' },
              { prop: 'dealCost', label: '成交成本', format: 'money' },
              { prop: 'roi', label: 'ROI', format: 'decimal' }
            ],
            exportApi: '/api/analysis/channels/export',
            exportAuth: 'analysis:channels:export'
          }
        }
      }
    ]
  },
  {
    path: '/products',
    name: 'Products',
    title: `${P}产品分析`,
    icon: 'ri:book-open-line',
    roles: ['ADMIN', 'BOSS', 'OPERATION', 'DATA_ANALYST'],
    pages: [
      {
        path: 'overview',
        name: 'ProductsOverview',
        title: `${P}概览`,
        board: {
          metricsApi: '/api/analysis/products/summary',
          metrics: [
            { key: 'productCount', label: `${P}产品数`, format: 'int' },
            { key: 'salesAmount', label: '销售额', format: 'money', unit: '元' },
            { key: 'actualAmount', label: '实收金额', format: 'money', unit: '元' },
            { key: 'refundAmount', label: '退款金额', format: 'money', unit: '元' },
            { key: 'orderCount', label: '订单数', format: 'int' },
            { key: 'dealCustomerCount', label: '成交客户', format: 'int' },
            { key: 'avgOrderAmount', label: '客单价', format: 'money', unit: '元' },
            { key: 'refundRate', label: '退款率', format: 'percent' }
          ],
          charts: [
            { title: `${P}销售排行`, type: 'hbar', api: '/api/analysis/products/sales-ranking' },
            { title: `${P}订单排行`, type: 'hbar', api: '/api/analysis/products/order-ranking' },
            { title: `${P}销售趋势`, type: 'line', api: '/api/analysis/products/sales-trend' },
            {
              title: `${P}渠道分布`,
              type: 'pie',
              api: '/api/analysis/products/channel-distribution'
            },
            {
              title: `${P}客单价对比`,
              type: 'hbar',
              api: '/api/analysis/products/avg-order-compare'
            },
            { title: `${P}退款排行`, type: 'hbar', api: '/api/analysis/products/refund-ranking' }
          ]
        }
      },
      {
        path: 'detail',
        name: 'ProductsDetail',
        title: `${P}明细`,
        board: {
          table: {
            api: '/api/analysis/products/list',
            columns: [
              { prop: 'productName', label: `${P}产品`, width: 180 },
              { prop: 'productCategory', label: '分类' },
              { prop: 'leadCount', label: '线索数', format: 'int' },
              { prop: 'customerCount', label: '客户数', format: 'int' },
              { prop: 'dealCustomerCount', label: '成交客户', format: 'int' },
              { prop: 'orderCount', label: '订单数', format: 'int' },
              { prop: 'salesAmount', label: '销售额', format: 'money' },
              { prop: 'actualAmount', label: '实收金额', format: 'money' },
              { prop: 'refundAmount', label: '退款金额', format: 'money' },
              { prop: 'avgOrderAmount', label: '客单价', format: 'money' },
              { prop: 'refundRate', label: '退款率', format: 'percent' }
            ],
            exportApi: '/api/analysis/products/export',
            exportAuth: 'analysis:products:export'
          }
        }
      }
    ]
  },
  {
    path: '/teams',
    name: 'Teams',
    title: '团队分析',
    icon: 'ri:team-line',
    roles: ['ADMIN', 'BOSS', 'SALES_MANAGER', 'DATA_ANALYST'],
    pages: [
      {
        path: 'overview',
        name: 'TeamsOverview',
        title: '团队概览',
        board: {
          metricsApi: '/api/analysis/teams/summary',
          metrics: [
            { key: 'salesAmount', label: '团队销售额', format: 'money', unit: '元' },
            { key: 'actualAmount', label: '团队实收', format: 'money', unit: '元' },
            { key: 'orderCount', label: '团队订单数', format: 'int' },
            { key: 'leadCount', label: '团队线索数', format: 'int' },
            { key: 'dealCustomerCount', label: '成交客户', format: 'int' },
            { key: 'memberCount', label: '在职销售', format: 'int', unit: '人' },
            { key: 'perCapitaAmount', label: '人均销售额', format: 'money', unit: '元' },
            { key: 'refundRate', label: '团队退款率', format: 'percent' }
          ],
          charts: [
            { title: '部门业绩排行', type: 'hbar', api: '/api/analysis/teams/dept-ranking' },
            { title: '销售人员业绩排行', type: 'hbar', api: '/api/analysis/teams/user-ranking' },
            {
              title: '团队趋势对比',
              type: 'multiline',
              api: '/api/analysis/teams/trend-compare',
              span: 24,
              height: '380px'
            }
          ]
        }
      },
      {
        path: 'detail',
        name: 'TeamsDetail',
        title: '团队明细',
        board: {
          table: {
            api: '/api/analysis/teams/list',
            columns: [
              { prop: 'deptName', label: '部门' },
              { prop: 'salesUserName', label: '销售人员' },
              { prop: 'leadCount', label: '线索数', format: 'int' },
              { prop: 'customerCount', label: '客户数', format: 'int' },
              { prop: 'dealCustomerCount', label: '成交客户', format: 'int' },
              { prop: 'orderCount', label: '订单数', format: 'int' },
              { prop: 'salesAmount', label: '销售额', format: 'money' },
              { prop: 'actualAmount', label: '实收金额', format: 'money' },
              { prop: 'refundAmount', label: '退款金额', format: 'money' }
            ],
            exportApi: '/api/analysis/teams/export',
            exportAuth: 'analysis:teams:export'
          }
        }
      }
    ]
  },
  {
    path: '/regions',
    name: 'Regions',
    title: '地域分析',
    icon: 'ri:map-pin-line',
    roles: MGMT,
    pages: [
      {
        path: 'overview',
        name: 'RegionsOverview',
        title: '地域概览',
        board: {
          metricsApi: '/api/analysis/regions/summary',
          metrics: [
            { key: 'provinceCount', label: '覆盖省份', format: 'int' },
            { key: 'cityCount', label: '覆盖城市', format: 'int' },
            { key: 'salesAmount', label: '地域销售额', format: 'money', unit: '元' },
            { key: 'customerCount', label: '地域客户数', format: 'int' },
            { key: 'leadCount', label: '地域线索数', format: 'int' },
            { key: 'orderCount', label: '地域订单数', format: 'int' },
            { key: 'avgOrderAmount', label: '地域客单价', format: 'money', unit: '元' }
          ],
          charts: [
            {
              title: '中国地域销售热力图',
              type: 'map',
              api: '/api/analysis/regions/map',
              span: 24,
              height: '520px'
            },
            { title: '省份销售排行', type: 'hbar', api: '/api/analysis/regions/province-ranking' },
            { title: '城市销售排行', type: 'hbar', api: '/api/analysis/regions/city-ranking' },
            { title: '地域线索分布', type: 'pie', api: '/api/analysis/regions/lead-distribution' },
            {
              title: '地域客户分布',
              type: 'pie',
              api: '/api/analysis/regions/customer-distribution'
            },
            {
              title: '地域渠道偏好',
              type: 'hbar',
              api: '/api/analysis/regions/channel-preference'
            },
            { title: `地域${P}偏好`, type: 'hbar', api: '/api/analysis/regions/product-preference' }
          ]
        }
      },
      {
        path: 'detail',
        name: 'RegionsDetail',
        title: '地域明细',
        board: {
          table: {
            api: '/api/analysis/regions/list',
            columns: [
              { prop: 'province', label: '省份' },
              { prop: 'city', label: '城市' },
              { prop: 'leadCount', label: '线索数', format: 'int' },
              { prop: 'customerCount', label: '客户数', format: 'int' },
              { prop: 'orderCount', label: '订单数', format: 'int' },
              { prop: 'salesAmount', label: '销售额', format: 'money' },
              { prop: 'actualAmount', label: '实收金额', format: 'money' }
            ],
            exportApi: '/api/analysis/regions/export',
            exportAuth: 'analysis:regions:export'
          }
        }
      }
    ]
  },
  {
    path: '/funnels',
    name: 'Funnels',
    title: '转化漏斗',
    icon: 'ri:filter-3-line',
    roles: ['ADMIN', 'BOSS', 'SALES_MANAGER', 'OPERATION', 'DATA_ANALYST'],
    pages: [
      {
        path: 'overall',
        name: 'FunnelsOverall',
        title: '总体转化漏斗',
        board: {
          charts: [
            {
              title: '总体转化漏斗',
              type: 'funnel',
              api: '/api/analysis/funnels/overall',
              span: 24,
              height: '460px'
            }
          ]
        }
      }
    ]
  },
  {
    path: '/refunds',
    name: 'Refunds',
    title: '退款分析',
    icon: 'ri:refund-2-line',
    roles: ['ADMIN', 'BOSS', 'SALES_MANAGER', 'FINANCE', 'DATA_ANALYST'],
    pages: [
      {
        path: 'overview',
        name: 'RefundsOverview',
        title: '退款概览',
        board: {
          metricsApi: '/api/analysis/refunds/summary',
          metrics: [
            { key: 'refundOrderCount', label: '退款订单数', format: 'int' },
            { key: 'refundAmount', label: '退款金额', format: 'money', unit: '元' },
            { key: 'fullRefundCount', label: '全额退款', format: 'int' },
            { key: 'partialRefundCount', label: '部分退款', format: 'int' },
            { key: 'avgRefundAmount', label: '平均退款金额', format: 'money', unit: '元' },
            { key: 'refundRate', label: '退款率', format: 'percent' }
          ],
          charts: [
            { title: '退款趋势', type: 'line', api: '/api/analysis/refunds/trend' },
            {
              title: '退款原因分布',
              type: 'pie',
              api: '/api/analysis/refunds/reason-distribution'
            },
            { title: `${P}退款排行`, type: 'hbar', api: '/api/analysis/refunds/product-ranking' },
            { title: '渠道退款排行', type: 'hbar', api: '/api/analysis/refunds/channel-ranking' },
            { title: '销售退款排行', type: 'hbar', api: '/api/analysis/refunds/user-ranking' },
            {
              title: '退款金额区间',
              type: 'hbar',
              api: '/api/analysis/refunds/amount-range-distribution'
            }
          ]
        }
      },
      {
        path: 'detail',
        name: 'RefundsDetail',
        title: '退款明细',
        board: {
          table: {
            api: '/api/analysis/refunds/list',
            columns: [
              { prop: 'refundNo', label: '退款单号', width: 200 },
              { prop: 'orderNo', label: '订单编号', width: 190 },
              { prop: 'channelName', label: '渠道' },
              { prop: 'productName', label: `${P}产品`, width: 150 },
              { prop: 'salesUserName', label: '销售' },
              { prop: 'deptName', label: '部门' },
              { prop: 'refundAmount', label: '退款金额', format: 'money' },
              { prop: 'refundType', label: '类型', format: 'refundType' },
              { prop: 'refundStatus', label: '状态', format: 'refundStatus' },
              { prop: 'refundTime', label: '退款时间', format: 'datetime', width: 160 }
            ],
            exportApi: '/api/analysis/refunds/export',
            exportAuth: 'analysis:refunds:export',
            paged: true
          }
        }
      }
    ]
  },
  {
    path: '/targets',
    name: 'Targets',
    title: '目标与预算',
    icon: 'ri:flag-line',
    roles: ['ADMIN', 'BOSS', 'SALES_MANAGER', 'OPERATION', 'DATA_ANALYST'],
    pages: [
      {
        path: 'manage',
        name: 'TargetsManage',
        title: '目标与预算管理',
        component: '/yunlan/targets/index'
      }
    ]
  },
  {
    path: '/reports',
    name: 'Reports',
    title: '报表中心',
    icon: 'ri:file-chart-line',
    roles: ['ADMIN', 'BOSS', 'FINANCE', 'DATA_ANALYST'],
    pages: [
      {
        path: 'center',
        name: 'ReportsCenter',
        title: '报表中心',
        component: '/yunlan/reports/index'
      }
    ]
  },
  {
    path: '/metrics',
    name: 'Metrics',
    title: '指标中心',
    icon: 'ri:compass-3-line',
    roles: MGMT,
    pages: [
      { path: 'dict', name: 'MetricsDict', title: '指标字典', component: '/yunlan/metrics/index' }
    ]
  },
  {
    path: '/data',
    name: 'DataCenter',
    title: '数据中心',
    icon: 'ri:database-2-line',
    roles: ['ADMIN', 'OPERATION', 'DATA_ANALYST'],
    pages: [
      { path: 'import', name: 'DataImport', title: 'Excel 导入', component: '/yunlan/data/import' },
      {
        path: 'quality',
        name: 'DataQuality',
        title: '数据质量监控',
        component: '/yunlan/data/quality'
      },
      { path: 'jobs', name: 'DataJobs', title: '汇总任务记录', component: '/yunlan/data/jobs' }
    ]
  },
  {
    path: '/system',
    name: 'System',
    title: '系统管理',
    icon: 'ri:settings-3-line',
    roles: ['ADMIN'],
    pages: [
      { path: 'users', name: 'SystemUsers', title: '用户管理', component: '/yunlan/system/users' },
      { path: 'roles', name: 'SystemRoles', title: '角色管理', component: '/yunlan/system/roles' },
      { path: 'depts', name: 'SystemDepts', title: '部门管理', component: '/yunlan/system/depts' },
      { path: 'menus', name: 'SystemMenus', title: '菜单权限', component: '/yunlan/system/menus' },
      {
        path: 'logs',
        name: 'SystemLogs',
        title: '操作与登录日志',
        component: '/yunlan/system/logs'
      }
    ]
  }
]

// ===== boardKey 注册表 =====
const registry = new Map<string, BoardConfig>()
for (const mod of boardModules) {
  for (const page of mod.pages) {
    if (page.board) {
      registry.set(`${mod.name}.${page.name}`, page.board)
    }
  }
}

export function getBoardConfig(key: string): BoardConfig | undefined {
  return registry.get(key)
}
