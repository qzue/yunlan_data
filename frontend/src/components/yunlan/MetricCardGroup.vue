<template>
  <el-row :gutter="12" class="metric-card-group">
    <el-col v-for="item in items" :key="item.key" :xs="12" :sm="8" :md="6" :lg="4" class="mb-3">
      <div class="metric-card art-custom-card">
        <div class="metric-label">{{ item.label }}</div>
        <div class="metric-value">
          {{ formatValue(data?.[item.key], item.format) }}
          <span v-if="item.unit" class="metric-unit">{{ item.unit }}</span>
        </div>
      </div>
    </el-col>
  </el-row>
</template>

<script setup lang="ts">
  import { formatValue } from '@/api/yunlan'

  defineOptions({ name: 'MetricCardGroup' })

  export interface MetricDef {
    key: string
    label: string
    format?: 'money' | 'int' | 'percent' | 'decimal'
    unit?: string
  }

  defineProps<{
    items: MetricDef[]
    data: Record<string, unknown> | null
  }>()
</script>

<style scoped>
  .metric-card {
    padding: 16px;
    background: var(--art-main-bg-color, var(--el-bg-color));
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
  }

  .metric-label {
    font-size: 13px;
    color: var(--el-text-color-secondary);
  }

  .metric-value {
    margin-top: 6px;
    font-size: 22px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }

  .metric-unit {
    margin-left: 2px;
    font-size: 12px;
    font-weight: 400;
    color: var(--el-text-color-secondary);
  }
</style>
