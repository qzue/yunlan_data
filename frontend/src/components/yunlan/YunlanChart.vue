<template>
  <div class="yunlan-chart art-custom-card">
    <div class="chart-title">{{ title }}</div>
    <div v-if="empty" class="chart-empty">
      <el-empty description="暂无数据" :image-size="70" />
    </div>
    <div v-show="!empty" ref="chartEl" class="chart-body" :style="{ height }"></div>
  </div>
</template>

<script setup lang="ts">
  import { nextTick, onBeforeUnmount, onMounted, ref, watch, computed } from 'vue'
  import { echarts } from '@/plugins/echarts'
  import { FunnelChart } from 'echarts/charts'
  import { useSettingStore } from '@/store/modules/setting'
  import { storeToRefs } from 'pinia'
  import type { EChartsOption } from 'echarts'

  defineOptions({ name: 'YunlanChart' })

  echarts.use([FunnelChart])

  const props = withDefaults(
    defineProps<{
      title: string
      option: EChartsOption | null
      height?: string
    }>(),
    { height: '320px' }
  )

  const chartEl = ref<HTMLElement | null>(null)
  const settingStore = useSettingStore()
  const { isDark } = storeToRefs(settingStore)
  let chart: echarts.ECharts | null = null
  let observer: ResizeObserver | null = null

  const empty = computed(() => !props.option)

  const render = async () => {
    if (!props.option) return
    // 等待 v-show 生效后再初始化，避免在 0 尺寸容器上 init
    await nextTick()
    const el = chartEl.value
    if (!el || el.clientWidth === 0 || el.clientHeight === 0) {
      // 容器尚不可见（页面过渡中），交给 ResizeObserver 在可见后补渲染
      ensureObserver(el)
      return
    }
    if (!chart) {
      chart = echarts.init(el, isDark.value ? 'dark' : undefined)
      ensureObserver(el)
    }
    chart.setOption({ backgroundColor: 'transparent', ...props.option }, true)
  }

  const ensureObserver = (el: HTMLElement | null) => {
    if (!el || observer) return
    observer = new ResizeObserver(() => {
      if (!el.clientWidth || !el.clientHeight) return
      if (!chart) {
        render()
      } else {
        chart.resize()
      }
    })
    observer.observe(el)
  }

  watch(
    () => props.option,
    () => render()
  )

  watch(isDark, () => {
    // 主题切换重建实例以应用主题
    chart?.dispose()
    chart = null
    render()
  })

  onMounted(render)

  onBeforeUnmount(() => {
    observer?.disconnect()
    chart?.dispose()
    chart = null
  })
</script>

<style scoped>
  .yunlan-chart {
    padding: 16px;
    background: var(--art-main-bg-color, var(--el-bg-color));
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
  }

  .chart-title {
    margin-bottom: 8px;
    font-size: 14px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  .chart-empty {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 240px;
  }
</style>
