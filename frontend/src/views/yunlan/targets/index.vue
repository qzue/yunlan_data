<template>
  <div class="p-1">
    <div v-if="canViewCompletion" class="art-custom-card panel">
      <div class="panel-header">
        <span class="panel-title">销售目标完成度（{{ year }} 年 {{ month }} 月）</span>
        <div>
          <el-date-picker
            v-model="monthValue"
            type="month"
            value-format="YYYY-MM"
            style="width: 130px"
            @change="loadAll"
          />
        </div>
      </div>
      <el-table :data="completion" v-loading="loading" size="small" stripe>
        <el-table-column prop="deptName" label="部门" />
        <el-table-column prop="salesUserName" label="销售人员">
          <template #default="{ row }">{{ row.salesUserName || '—' }}</template>
        </el-table-column>
        <el-table-column prop="targetAmount" label="目标销售额">
          <template #default="{ row }">{{ formatValue(row.targetAmount, 'money') }}</template>
        </el-table-column>
        <el-table-column prop="actualAmount" label="实际完成">
          <template #default="{ row }">{{ formatValue(row.actualAmount, 'money') }}</template>
        </el-table-column>
        <el-table-column label="完成率" width="220">
          <template #default="{ row }">
            <el-progress
              :percentage="Math.min(Math.round(Number(row.completionRate) * 100), 100)"
              :status="Number(row.completionRate) >= 1 ? 'success' : undefined"
            />
          </template>
        </el-table-column>
        <el-table-column prop="gapAmount" label="目标差额">
          <template #default="{ row }">{{ formatValue(row.gapAmount, 'money') }}</template>
        </el-table-column>
      </el-table>
    </div>

    <div v-if="canViewCompanyBudget" class="art-custom-card panel mt-3">
      <div class="panel-header">
        <span class="panel-title">销售目标配置</span>
        <el-button
          v-auth="'analysis:targets:edit'"
          size="small"
          type="primary"
          @click="openTargetDialog()"
        >
          新增目标
        </el-button>
      </div>
      <el-table :data="targets" size="small" stripe>
        <el-table-column prop="targetMonth" label="月份" width="70" />
        <el-table-column prop="deptName" label="部门" />
        <el-table-column prop="salesUserName" label="销售人员">
          <template #default="{ row }">{{ row.salesUserName || '—' }}</template>
        </el-table-column>
        <el-table-column prop="targetAmount" label="目标销售额">
          <template #default="{ row }">{{ formatValue(row.targetAmount, 'money') }}</template>
        </el-table-column>
        <el-table-column prop="targetOrderCount" label="目标订单数" />
        <el-table-column prop="targetCustomerCount" label="目标成交客户" />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button
              v-auth="'analysis:targets:edit'"
              link
              type="primary"
              @click="openTargetDialog(row)"
              >编辑</el-button
            >
            <el-button
              v-auth="'analysis:targets:edit'"
              link
              type="danger"
              @click="removeTarget(row)"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div v-if="canViewTargetConfig" class="art-custom-card panel mt-3">
      <div class="panel-header">
        <span class="panel-title">渠道预算消耗</span>
      </div>
      <el-table :data="budgetUsage" size="small" stripe>
        <el-table-column prop="channelName" label="渠道" />
        <el-table-column prop="budgetAmount" label="预算金额">
          <template #default="{ row }">{{ formatValue(row.budgetAmount, 'money') }}</template>
        </el-table-column>
        <el-table-column prop="usedAmount" label="已消耗">
          <template #default="{ row }">{{ formatValue(row.usedAmount, 'money') }}</template>
        </el-table-column>
        <el-table-column label="消耗率" width="220">
          <template #default="{ row }">
            <el-progress
              :percentage="Math.min(Math.round(Number(row.usedRate) * 100), 100)"
              :status="Number(row.usedRate) > 1 ? 'exception' : undefined"
            />
          </template>
        </el-table-column>
        <el-table-column prop="remainAmount" label="剩余额度">
          <template #default="{ row }">{{ formatValue(row.remainAmount, 'money') }}</template>
        </el-table-column>
        <el-table-column prop="actualAmount" label="带来实收">
          <template #default="{ row }">{{ formatValue(row.actualAmount, 'money') }}</template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑目标' : '新增目标'" width="480px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="月份">
          <el-input-number v-model="form.targetMonth" :min="1" :max="12" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="form.deptId" style="width: 100%" @change="onDeptChange">
            <el-option label="公司整体" :value="0" />
            <el-option v-for="d in depts" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="销售人员">
          <el-select v-model="form.salesUserId" style="width: 100%" @change="onUserChange">
            <el-option label="部门整体" :value="0" />
            <el-option v-for="u in salesUsers" :key="u.id" :label="u.name" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标销售额">
          <el-input-number v-model="form.targetAmount" :min="0" :step="10000" style="width: 100%" />
        </el-form-item>
        <el-form-item label="目标订单数">
          <el-input-number v-model="form.targetOrderCount" :min="0" />
        </el-form-item>
        <el-form-item label="目标成交客户">
          <el-input-number v-model="form.targetCustomerCount" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTarget">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, reactive, ref, computed } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { analysisGet, analysisPost, analysisPut, analysisDel, formatValue } from '@/api/yunlan'
  import { useUserStore } from '@/store/modules/user'

  defineOptions({ name: 'TargetsManage' })

  const userStore = useUserStore()
  const permissions = computed(() => userStore.getUserInfo.buttons ?? [])
  const hasPermission = (code: string) => permissions.value.includes(code)
  const canViewCompletion = computed(() => hasPermission('analysis:targets:completion'))
  const canViewTargetConfig = computed(
    () =>
      hasPermission('analysis:targets:sales-config') ||
      hasPermission('analysis:targets:dept-config')
  )
  const canViewCompanyBudget = computed(
    () =>
      userStore.getUserInfo.dataScope === 1 &&
      (hasPermission('analysis:targets:budget-usage') ||
        hasPermission('analysis:targets:budget-config'))
  )
  const canEditTargets = computed(() => hasPermission('analysis:targets:edit'))

  const now = new Date()
  const monthValue = ref(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`)
  const year = computed(() => Number(monthValue.value.slice(0, 4)))
  const month = computed(() => Number(monthValue.value.slice(5, 7)))

  const loading = ref(false)
  const completion = ref<any[]>([])
  const targets = ref<any[]>([])
  const budgetUsage = ref<any[]>([])
  const depts = ref<any[]>([])
  const salesUsers = ref<any[]>([])

  const dialogVisible = ref(false)
  const form = reactive<Record<string, any>>({})

  const loadAll = async () => {
    loading.value = true
    try {
      const completionRequest = canViewCompletion.value
        ? analysisGet('/api/analysis/targets/completion', {
            year: year.value,
            month: month.value
          })
        : Promise.resolve([])
      const targetsRequest = canViewTargetConfig.value
        ? analysisGet('/api/analysis/targets/sales/list', {
            year: year.value,
            month: month.value
          })
        : Promise.resolve([])
      const budgetRequest = canViewCompanyBudget.value
        ? analysisGet('/api/analysis/targets/budgets/usage', {
            year: year.value,
            month: month.value
          })
        : Promise.resolve([])
      const [c, t, b] = await Promise.all([completionRequest, targetsRequest, budgetRequest])
      completion.value = c
      targets.value = t
      budgetUsage.value = b
    } finally {
      loading.value = false
    }
  }

  const openTargetDialog = (row?: any) => {
    Object.assign(
      form,
      row ?? {
        id: undefined,
        targetYear: year.value,
        targetMonth: month.value,
        deptId: 0,
        deptName: '公司整体',
        salesUserId: 0,
        salesUserName: null,
        targetAmount: 0,
        targetOrderCount: 0,
        targetCustomerCount: 0
      }
    )
    dialogVisible.value = true
  }

  const onDeptChange = (id: number) => {
    form.deptName = id === 0 ? '公司整体' : depts.value.find((d) => d.id === id)?.name
  }

  const onUserChange = (id: number) => {
    form.salesUserName = id === 0 ? null : salesUsers.value.find((u) => u.id === id)?.name
  }

  const saveTarget = async () => {
    form.targetYear = year.value
    if (form.id) {
      await analysisPut(`/api/analysis/targets/sales/${form.id}`, form)
    } else {
      await analysisPost('/api/analysis/targets/sales', form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadAll()
  }

  const removeTarget = async (row: any) => {
    await ElMessageBox.confirm(`确认删除该目标配置？`, '提示', { type: 'warning' })
    await analysisDel(`/api/analysis/targets/sales/${row.id}`)
    ElMessage.success('已删除')
    loadAll()
  }

  onMounted(async () => {
    if (canEditTargets.value) {
      analysisGet('/api/common/options/depts').then((d) => (depts.value = d))
      analysisGet('/api/common/options/sales-users').then((d) => (salesUsers.value = d))
    }
    loadAll()
  })
</script>

<style scoped>
  .panel {
    padding: 16px;
    background: var(--art-main-bg-color, var(--el-bg-color));
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
  }

  .panel-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
  }

  .panel-title {
    font-size: 14px;
    font-weight: 600;
  }
</style>
