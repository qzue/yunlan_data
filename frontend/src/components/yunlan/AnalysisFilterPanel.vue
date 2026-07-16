<template>
  <div class="filter-panel art-custom-card">
    <el-form inline @submit.prevent>
      <el-form-item label="时间">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :shortcuts="shortcuts"
          style="width: 260px"
        />
      </el-form-item>
      <el-form-item v-if="show('granularity')" label="粒度">
        <el-select v-model="query.timeGranularity" style="width: 90px">
          <el-option label="日" value="DAY" />
          <el-option label="周" value="WEEK" />
          <el-option label="月" value="MONTH" />
          <el-option label="季" value="QUARTER" />
          <el-option label="年" value="YEAR" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="show('channel')" label="渠道">
        <el-select v-model="query.channelId" clearable placeholder="全部" style="width: 130px">
          <el-option v-for="c in channels" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="show('product')" :label="P">
        <el-select v-model="query.productId" clearable placeholder="全部" style="width: 170px">
          <el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="show('dept')" label="部门">
        <el-select v-model="query.deptId" clearable placeholder="全部" style="width: 130px">
          <el-option v-for="d in depts" :key="d.id" :label="d.name" :value="d.id" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="show('salesUser')" label="销售">
        <el-select
          v-model="query.salesUserId"
          clearable
          placeholder="全部"
          style="width: 120px"
          :disabled="salesLocked"
        >
          <el-option v-for="u in salesUsers" :key="u.id" :label="u.name" :value="u.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="emitSearch">查询</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, reactive, ref, watch } from 'vue'
  import { analysisGet } from '@/api/yunlan'
  import { useUserStore } from '@/store/modules/user'
  import { PRODUCT_TERM as P } from '@/config/yunlan'

  defineOptions({ name: 'AnalysisFilterPanel' })

  const props = withDefaults(
    defineProps<{
      /** 启用的筛选项：granularity / channel / product / dept / salesUser */
      filters?: string[]
    }>(),
    { filters: () => ['granularity', 'channel', 'product', 'dept', 'salesUser'] }
  )

  const emit = defineEmits<{ search: [query: Record<string, any>] }>()

  const userStore = useUserStore()
  /** SALES 角色锁定为本人，选择器禁用 */
  const salesLocked = computed(() => {
    const roles = userStore.info?.roles ?? []
    return roles.includes('SALES') && !roles.some((r: string) => r !== 'SALES')
  })

  const show = (name: string) => props.filters.includes(name)

  const today = new Date()
  const fmt = (d: Date) => d.toISOString().slice(0, 10)
  const daysAgo = (n: number) => {
    const d = new Date()
    d.setDate(d.getDate() - n)
    return d
  }

  const dateRange = ref<[string, string]>([fmt(daysAgo(29)), fmt(today)])

  const shortcuts = [
    { text: '今日', value: () => [new Date(), new Date()] },
    { text: '近7天', value: () => [daysAgo(6), new Date()] },
    { text: '近30天', value: () => [daysAgo(29), new Date()] },
    {
      text: '本月',
      value: () => [new Date(today.getFullYear(), today.getMonth(), 1), new Date()]
    },
    {
      text: '今年',
      value: () => [new Date(today.getFullYear(), 0, 1), new Date()]
    }
  ]

  const query = reactive<Record<string, any>>({
    timeGranularity: 'DAY',
    channelId: undefined,
    productId: undefined,
    deptId: undefined,
    salesUserId: undefined
  })

  const channels = ref<any[]>([])
  const products = ref<any[]>([])
  const depts = ref<any[]>([])
  const salesUsers = ref<any[]>([])

  const buildQuery = () => ({
    ...query,
    startDate: dateRange.value?.[0],
    endDate: dateRange.value?.[1]
  })

  const emitSearch = () => emit('search', buildQuery())

  // 条件变更自动查询（保留手动按钮）
  // 注意：直接 watch reactive 对象，不能用展开产生新引用（会造成无限触发）
  watch(dateRange, () => emitSearch())
  watch(query, () => emitSearch())

  onMounted(async () => {
    const loads: Promise<void>[] = []
    if (show('channel'))
      loads.push(analysisGet('/api/common/options/channels').then((d) => (channels.value = d)))
    if (show('product'))
      loads.push(analysisGet('/api/common/options/products').then((d) => (products.value = d)))
    if (show('dept'))
      loads.push(analysisGet('/api/common/options/depts').then((d) => (depts.value = d)))
    if (show('salesUser'))
      loads.push(analysisGet('/api/common/options/sales-users').then((d) => (salesUsers.value = d)))
    await Promise.allSettled(loads)
    emitSearch()
  })

  defineExpose({ buildQuery })
</script>

<style scoped>
  .filter-panel {
    padding: 14px 16px 0;
    margin-bottom: 12px;
    background: var(--art-main-bg-color, var(--el-bg-color));
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
  }
</style>
