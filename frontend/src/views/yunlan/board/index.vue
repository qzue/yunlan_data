<template>
  <div class="yunlan-board art-full-height" v-if="config">
    <AnalysisFilterPanel v-if="showFilter" :filters="config.filters" @search="onSearch" />

    <MetricCardGroup v-if="config.metrics" :items="config.metrics" :data="metricsData" />

    <el-row v-if="config.charts?.length" :gutter="12">
      <el-col
        v-for="(chart, i) in config.charts"
        :key="chart.api + i"
        :xs="24"
        :md="chart.span ?? 12"
        class="mb-3"
      >
        <YunlanChart
          v-loading="loading"
          :title="chart.title"
          :option="chartOptions[i]"
          :height="chart.height ?? '320px'"
        />
      </el-col>
    </el-row>

    <div v-if="config.table" class="table-panel art-custom-card">
      <div class="table-toolbar">
        <span class="table-title">数据明细</span>
        <el-button
          v-if="config.table.exportApi"
          v-auth="config.table.exportAuth ?? ''"
          size="small"
          type="primary"
          plain
          :loading="exporting"
          @click="onExport"
        >
          导出 Excel
        </el-button>
      </div>
      <el-table :data="tableRows" v-loading="loading" size="small" stripe>
        <el-table-column
          v-for="col in config.table.columns"
          :key="col.prop"
          :prop="col.prop"
          :label="col.label"
          :width="col.width"
          show-overflow-tooltip
        >
          <template #default="{ row }">{{ formatCell(row[col.prop], col.format) }}</template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-if="config.table.paged"
        class="mt-3"
        layout="total, prev, pager, next, sizes"
        :total="tableTotal"
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        @change="loadTable"
      />
    </div>
  </div>
  <el-empty v-else description="页面配置不存在" />
</template>

<script setup lang="ts">
  import { computed, onMounted, ref, watch } from 'vue'
  import { useRoute } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import AnalysisFilterPanel from '@/components/yunlan/AnalysisFilterPanel.vue'
  import MetricCardGroup from '@/components/yunlan/MetricCardGroup.vue'
  import YunlanChart from '@/components/yunlan/YunlanChart.vue'
  import { buildOption } from '@/components/yunlan/chartOptions'
  import { analysisGet, downloadExcel, formatValue } from '@/api/yunlan'
  import { getBoardConfig, type BoardConfig } from '../boards'

  defineOptions({ name: 'YunlanBoard' })

  const route = useRoute()
  const config = computed<BoardConfig | undefined>(() =>
    getBoardConfig(String(route.meta.boardKey ?? ''))
  )
  /** filters: [] 表示该页无需筛选面板（如实时看板），挂载时直接加载 */
  const showFilter = computed(() => (config.value?.filters?.length ?? 1) > 0)

  const loading = ref(false)
  const exporting = ref(false)
  const metricsData = ref<Record<string, unknown> | null>(null)
  // echarts option 深层类型经 Vue ref unwrap 后与 EChartsOption 不兼容，此处用 any 存储
  const chartOptions = ref<any[]>([])
  const tableRows = ref<any[]>([])
  const tableTotal = ref(0)
  const pageNum = ref(1)
  const pageSize = ref(20)
  let currentQuery: Record<string, any> = {}

  const ENUM_LABELS: Record<string, Record<string, string>> = {
    orderStatus: { 1: '待支付', 2: '已支付', 3: '已取消', 4: '已全额退款', 5: '部分退款' },
    payStatus: { 0: '未支付', 1: '已支付', 2: '部分退款', 3: '已全额退款' },
    payMethod: { 1: '微信', 2: '支付宝', 3: '银行卡', 4: '对公转账', 5: '现金', 99: '其他' },
    leadStatus: { 1: '待处理', 2: '有效', 3: '无效', 4: '重复', 5: '已转客户' },
    customerStatus: { 1: '潜在', 2: '意向', 3: '成交', 4: '流失', 5: '无效' },
    customerLevel: { 1: '普通', 2: '银牌', 3: '金牌', 4: '钻石' },
    intention: { HIGH: '高意向', MIDDLE: '中意向', LOW: '低意向', NONE: '无意向' },
    refundStatus: { 1: '处理中', 2: '退款成功', 3: '退款失败' },
    refundType: { 1: '部分退款', 2: '全额退款' },
    yesNo: { 0: '否', 1: '是' }
  }

  const formatCell = (value: unknown, format?: string) => {
    // 无格式列（编号/姓名/手机号等）原样展示，避免数字串被千分位化
    if (!format) {
      return value ?? '-'
    }
    if (ENUM_LABELS[format]) {
      return ENUM_LABELS[format][String(value)] ?? value ?? '-'
    }
    if (format === 'datetime') {
      return value ? String(value).replace('T', ' ') : '-'
    }
    return formatValue(value, format)
  }

  const load = async () => {
    const cfg = config.value
    if (!cfg) return
    loading.value = true
    try {
      const jobs: Promise<unknown>[] = []
      if (cfg.metricsApi) {
        jobs.push(analysisGet(cfg.metricsApi, currentQuery).then((d) => (metricsData.value = d)))
      }
      if (cfg.charts?.length) {
        chartOptions.value = new Array(cfg.charts.length).fill(null)
        cfg.charts.forEach((chart, i) => {
          jobs.push(
            analysisGet(chart.api, { ...currentQuery, ...chart.params }).then((d) => {
              chartOptions.value[i] = buildOption(chart.type, d)
            })
          )
        })
      }
      if (cfg.table) {
        jobs.push(loadTable())
      }
      await Promise.allSettled(jobs)
    } finally {
      loading.value = false
    }
  }

  const loadTable = async () => {
    const table = config.value?.table
    if (!table) return
    const params = table.paged
      ? { ...currentQuery, pageNum: pageNum.value, pageSize: pageSize.value }
      : currentQuery
    const data = await analysisGet(table.api, params)
    if (table.paged) {
      tableRows.value = data?.records ?? []
      tableTotal.value = data?.total ?? 0
    } else {
      tableRows.value = data ?? []
      tableTotal.value = tableRows.value.length
    }
  }

  const onSearch = (query: Record<string, any>) => {
    currentQuery = query
    pageNum.value = 1
    load()
  }

  const onExport = async () => {
    const table = config.value?.table
    if (!table?.exportApi) return
    exporting.value = true
    try {
      await downloadExcel(table.exportApi, currentQuery)
      ElMessage.success('导出成功')
    } catch (e: any) {
      ElMessage.error(e?.message || '导出失败')
    } finally {
      exporting.value = false
    }
  }

  // 同组件不同菜单复用：boardKey 变化时重置并重新加载
  watch(
    () => route.meta.boardKey,
    () => {
      metricsData.value = null
      chartOptions.value = []
      tableRows.value = []
      pageNum.value = 1
      if (!showFilter.value || Object.keys(currentQuery).length) load()
    }
  )

  onMounted(() => {
    if (!showFilter.value) {
      load()
    }
  })
</script>

<style scoped>
  .yunlan-board {
    padding: 4px;
  }

  .table-panel {
    padding: 16px;
    background: var(--art-main-bg-color, var(--el-bg-color));
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
  }

  .table-toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 10px;
  }

  .table-title {
    font-size: 14px;
    font-weight: 600;
  }
</style>
