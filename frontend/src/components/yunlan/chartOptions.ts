import type { EChartsOption } from 'echarts'
import { echarts } from '@/plugins/echarts'
import chinaGeo from '@/assets/geo/china.json'

// 注册中国地图（GeoJSON 本地化，不依赖 CDN）
echarts.registerMap('china', chinaGeo as any)

/** 后端统一返回结构 -> ECharts option 适配器 */

export interface TrendPoint {
  date: string
  value: number
}

export interface RankItem {
  name: string
  value: number
  count?: number
  rate?: number
}

export interface FunnelStage {
  name: string
  value: number
  rate: number
}

const PALETTE = [
  '#4C87F3',
  '#53C1F1',
  '#7BD4A0',
  '#F2C94C',
  '#F2994A',
  '#EB5757',
  '#9B8AFB',
  '#56CCF2'
]

export function lineOption(data: TrendPoint[]): EChartsOption | null {
  if (!data?.length) return null
  return {
    color: PALETTE,
    tooltip: { trigger: 'axis' },
    grid: { left: 8, right: 16, top: 30, bottom: 8, containLabel: true },
    xAxis: { type: 'category', data: data.map((d) => d.date), boundaryGap: false },
    yAxis: { type: 'value' },
    series: [
      { type: 'line', smooth: true, areaStyle: { opacity: 0.12 }, data: data.map((d) => d.value) }
    ]
  }
}

export function barOption(data: TrendPoint[]): EChartsOption | null {
  if (!data?.length) return null
  return {
    color: PALETTE,
    tooltip: { trigger: 'axis' },
    grid: { left: 8, right: 16, top: 30, bottom: 8, containLabel: true },
    xAxis: { type: 'category', data: data.map((d) => d.date) },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', barMaxWidth: 28, data: data.map((d) => d.value) }]
  }
}

/** 横向条形排行 */
export function hbarOption(data: RankItem[]): EChartsOption | null {
  if (!data?.length) return null
  const sorted = [...data].reverse()
  return {
    color: PALETTE,
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 8, right: 30, top: 10, bottom: 8, containLabel: true },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: sorted.map((d) => d.name) },
    series: [
      {
        type: 'bar',
        barMaxWidth: 18,
        label: { show: true, position: 'right' },
        data: sorted.map((d) => d.value)
      }
    ]
  }
}

export function pieOption(data: RankItem[]): EChartsOption | null {
  const valid = data?.filter((d) => Number(d.value) > 0)
  if (!valid?.length) return null
  return {
    color: PALETTE,
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, type: 'scroll' },
    series: [
      {
        type: 'pie',
        radius: ['42%', '68%'],
        center: ['50%', '44%'],
        itemStyle: { borderRadius: 4, borderWidth: 2, borderColor: 'transparent' },
        label: { show: false },
        data: valid.map((d) => ({ name: d.name, value: d.value }))
      }
    ]
  }
}

export function funnelOption(data: FunnelStage[]): EChartsOption | null {
  const valid = data?.filter((d) => Number(d.value) > 0)
  if (!valid?.length) return null
  return {
    color: PALETTE,
    tooltip: { trigger: 'item', formatter: '{b}: {c}' },
    series: [
      {
        type: 'funnel',
        left: '8%',
        width: '84%',
        top: 10,
        bottom: 10,
        sort: 'none',
        gap: 2,
        label: { show: true, position: 'inside', formatter: '{b} {c}' },
        data: valid.map((d) => ({ name: d.name, value: d.value }))
      }
    ]
  }
}

/** 多系列折线（团队趋势对比：rows [{statDate, deptName, salesAmount}]） */
export function multiLineOption(rows: Record<string, any>[]): EChartsOption | null {
  if (!rows?.length) return null
  const dates = [...new Set(rows.map((r) => String(r.statDate)))].sort()
  const groups = new Map<string, Map<string, number>>()
  for (const row of rows) {
    const name = String(row.deptName ?? row.name ?? '未知')
    if (!groups.has(name)) groups.set(name, new Map())
    groups.get(name)!.set(String(row.statDate), Number(row.salesAmount ?? row.value ?? 0))
  }
  return {
    color: PALETTE,
    tooltip: { trigger: 'axis' },
    legend: { top: 0 },
    grid: { left: 8, right: 16, top: 36, bottom: 8, containLabel: true },
    xAxis: { type: 'category', data: dates, boundaryGap: false },
    yAxis: { type: 'value' },
    series: [...groups.entries()].map(([name, points]) => ({
      name,
      type: 'line' as const,
      smooth: true,
      data: dates.map((d) => points.get(d) ?? 0)
    }))
  }
}

/** 中国地图热力图（name 需为省级行政区全称，如"广东省"） */
export function mapOption(data: RankItem[]): EChartsOption | null {
  const valid = data?.filter((d) => Number(d.value) > 0)
  if (!valid?.length) return null
  const max = Math.max(...valid.map((d) => Number(d.value)))
  return {
    tooltip: {
      trigger: 'item',
      formatter: (p: any) =>
        `${p.name}: ${Number.isNaN(p.value) ? '—' : Number(p.value).toLocaleString('zh-CN')}`
    },
    visualMap: {
      min: 0,
      max: max || 1,
      left: 16,
      bottom: 16,
      text: ['高', '低'],
      calculable: true,
      inRange: { color: ['#e8f1ff', '#8fb8f7', '#4C87F3', '#1d4fa8'] }
    },
    series: [
      {
        type: 'map',
        map: 'china',
        roam: true,
        scaleLimit: { min: 0.8, max: 3 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 12 }, itemStyle: { areaColor: '#F2C94C' } },
        select: { disabled: true },
        itemStyle: { borderColor: 'rgba(120, 150, 200, 0.5)' },
        data: valid.map((d) => ({ name: d.name, value: d.value }))
      }
    ]
  }
}

export type ChartType = 'line' | 'bar' | 'hbar' | 'pie' | 'funnel' | 'multiline' | 'map'

export function buildOption(type: ChartType, data: any): EChartsOption | null {
  switch (type) {
    case 'line':
      return lineOption(data)
    case 'bar':
      return barOption(data)
    case 'hbar':
      return hbarOption(data)
    case 'pie':
      return pieOption(data)
    case 'funnel':
      return funnelOption(data)
    case 'multiline':
      return multiLineOption(data)
    case 'map':
      return mapOption(data)
    default:
      return null
  }
}
