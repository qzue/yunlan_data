<template>
  <div class="bigscreen">
    <header class="bs-header">
      <h1>{{ BRAND_NAME }} · 经营数据大屏</h1>
      <div class="bs-time">{{ now }}</div>
      <el-button class="bs-exit" size="small" text @click="exit">退出大屏</el-button>
    </header>

    <div class="bs-metrics">
      <div v-for="m in coreMetrics" :key="m.label" class="bs-metric">
        <div class="bs-metric-label">{{ m.label }}</div>
        <div class="bs-metric-value">{{ m.value }}</div>
      </div>
    </div>

    <div class="bs-grid">
      <YunlanChart
        class="bs-chart"
        title="近 30 天销售额趋势"
        :option="trendOption"
        height="100%"
      />
      <YunlanChart class="bs-chart" title="转化漏斗" :option="funnelChart" height="100%" />
      <YunlanChart class="bs-chart" title="渠道销售 TOP" :option="channelOption" height="100%" />
      <YunlanChart class="bs-chart" :title="`${P}销售 TOP`" :option="productOption" height="100%" />
      <YunlanChart class="bs-chart" title="销售业绩 TOP" :option="userOption" height="100%" />
      <YunlanChart class="bs-chart" title="省份销售分布" :option="regionOption" height="100%" />
    </div>
  </div>
</template>

<script setup lang="ts">
  import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
  import { useRouter } from 'vue-router'
  import YunlanChart from '@/components/yunlan/YunlanChart.vue'
  import { buildOption } from '@/components/yunlan/chartOptions'
  import { analysisGet, formatValue } from '@/api/yunlan'
  import { BRAND_NAME, PRODUCT_TERM as P } from '@/config/yunlan'
  import type { EChartsOption } from 'echarts'

  defineOptions({ name: 'CockpitBigscreen' })

  const router = useRouter()
  const data = ref<Record<string, any>>({})
  const now = ref('')
  let dataTimer: number | null = null
  let clockTimer: number | null = null

  const coreMetrics = computed(() => {
    const period = data.value.core_metrics?.period ?? {}
    const today = data.value.core_metrics?.today ?? {}
    return [
      { label: '30天销售额(元)', value: formatValue(period.salesAmount, 'money') },
      { label: '30天实收(元)', value: formatValue(period.actualAmount, 'money') },
      { label: '30天订单数', value: formatValue(period.orderCount, 'int') },
      { label: '今日销售额(元)', value: formatValue(today.salesAmount, 'money') },
      { label: '今日订单数', value: formatValue(today.orderCount, 'int') },
      { label: '今日新增线索', value: formatValue(today.leadCount, 'int') },
      { label: '今日新增客户', value: formatValue(today.newCustomerCount, 'int') },
      { label: '今日成交客户', value: formatValue(today.dealCustomerCount, 'int') }
    ]
  })

  const trendOption = computed<EChartsOption | null>(() =>
    buildOption('line', data.value.sales_trend)
  )
  const funnelChart = computed<EChartsOption | null>(() => buildOption('funnel', data.value.funnel))
  const channelOption = computed<EChartsOption | null>(() =>
    buildOption('hbar', data.value.channel_top)
  )
  const productOption = computed<EChartsOption | null>(() =>
    buildOption('hbar', data.value.product_top)
  )
  const userOption = computed<EChartsOption | null>(() => buildOption('hbar', data.value.user_top))
  const regionOption = computed<EChartsOption | null>(() =>
    buildOption('map', data.value.region_map)
  )

  const load = async () => {
    data.value = await analysisGet('/api/analysis/bigscreen/summary')
  }

  const tick = () => {
    now.value = new Date().toLocaleString('zh-CN', { hour12: false })
  }

  const exit = () => router.push('/cockpit/overview')

  onMounted(() => {
    load()
    tick()
    dataTimer = window.setInterval(load, 60_000)
    clockTimer = window.setInterval(tick, 1000)
  })

  onBeforeUnmount(() => {
    if (dataTimer) clearInterval(dataTimer)
    if (clockTimer) clearInterval(clockTimer)
  })
</script>

<style scoped>
  .bigscreen {
    position: fixed;
    inset: 0;
    z-index: 1;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
    width: 100vw;
    height: 100dvh;
    min-height: 100dvh !important;
    padding: clamp(8px, 1.8vh, 20px) clamp(12px, 1.5vw, 28px);
    overflow: auto;
    color: #dbe4ff;
    background: radial-gradient(ellipse at top, #10203e 0%, #070d1d 70%);
  }

  .bs-header {
    position: relative;
    flex: none;
    margin-bottom: clamp(6px, 1.5vh, 18px);
    text-align: center;
  }

  .bs-header h1 {
    font-size: clamp(18px, 1.5vw, 26px);
    font-weight: 700;
    color: #e8f0ff;
    letter-spacing: 4px;
  }

  .bs-time {
    margin-top: 4px;
    font-size: 13px;
    color: #7f96c9;
  }

  .bs-exit {
    position: absolute;
    top: 0;
    right: 0;
    color: #7f96c9;
  }

  .bs-metrics {
    display: grid;
    flex: none;
    grid-template-columns: repeat(8, minmax(110px, 1fr));
    gap: clamp(6px, 0.7vw, 12px);
    margin-bottom: clamp(6px, 1.3vh, 16px);
  }

  .bs-metric {
    min-width: 0;
    padding: clamp(7px, 1.3vh, 14px) 8px;
    text-align: center;
    background: rgb(48 84 158 / 14%);
    border: 1px solid rgb(88 128 214 / 30%);
    border-radius: 8px;
  }

  .bs-metric-label {
    overflow: hidden;
    font-size: clamp(10px, 0.7vw, 12px);
    color: #8ca4d8;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .bs-metric-value {
    margin-top: clamp(2px, 0.6vh, 6px);
    overflow: hidden;
    font-size: clamp(14px, 1.15vw, 20px);
    font-weight: 700;
    color: #4dd0ff;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .bs-grid {
    display: grid;
    flex: 1;
    grid-template-rows: repeat(2, minmax(140px, 1fr));
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: clamp(6px, 1vh, 14px);
    min-height: 286px;
  }

  .bs-chart {
    display: flex;
    flex-direction: column;
    min-width: 0;
    min-height: 0;
    padding: clamp(8px, 1.2vh, 16px) !important;
    background: rgb(48 84 158 / 10%) !important;
    border: 1px solid rgb(88 128 214 / 25%) !important;
  }

  .bs-chart :deep(.chart-body) {
    flex: 1;
    height: auto !important;
    min-height: 0;
  }

  .bs-chart :deep(.chart-title) {
    flex: none;
    margin-bottom: clamp(3px, 0.7vh, 8px);
    font-size: clamp(11px, 0.8vw, 14px);
    color: #a8c0f0 !important;
  }

  @media (width <= 1200px) {
    .bs-metrics {
      grid-template-columns: repeat(4, 1fr);
    }

    .bs-grid {
      grid-template-rows: repeat(3, minmax(180px, 1fr));
      grid-template-columns: repeat(2, 1fr);
      min-height: 556px;
    }
  }

  @media (width <= 700px) {
    .bs-metrics {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .bs-grid {
      grid-template-rows: repeat(6, 220px);
      grid-template-columns: 1fr;
      min-height: 1345px;
    }
  }
</style>
