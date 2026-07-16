<template>
  <div class="system-list-page art-full-height">
    <div class="system-search art-card-xs"
      ><el-form :model="query" inline @submit.prevent="search">
        <el-form-item label="部门信息"
          ><el-input
            v-model="query.keyword"
            clearable
            placeholder="部门名称 / 编码 / 备注"
            style="width: 250px"
            @keyup.enter="search"
        /></el-form-item>
        <el-form-item label="状态"
          ><el-select v-model="query.status" clearable placeholder="全部状态" style="width: 140px"
            ><el-option label="启用" :value="1" /><el-option label="停用" :value="0" /></el-select
        ></el-form-item>
        <el-form-item class="search-actions"
          ><el-button @click="reset">重置</el-button
          ><el-button type="primary" @click="search"
            ><ArtSvgIcon icon="ri:search-line" class="mr-1" />查询</el-button
          ></el-form-item
        >
      </el-form></div
    >
    <el-card class="art-table-card system-table-card">
      <ArtTableHeader :loading="loading" layout="refresh,size,fullscreen,settings" @refresh="load"
        ><template #left
          ><div class="table-heading"
            ><span class="title-mark"></span
            ><div><strong>部门列表</strong><small> 树形展示组织层级</small></div></div
          ></template
        ></ArtTableHeader
      >
      <div class="system-table-actions"
        ><el-button v-auth="'system:dept:edit'" type="primary" @click="openDialog()"
          ><ArtSvgIcon icon="ri:organization-chart" class="mr-1" />新增部门</el-button
        ></div
      >
      <ArtTable
        :data="tree"
        :loading="loading"
        row-key="id"
        default-expand-all
        :tree-props="{ children: 'children' }"
        :pagination="{ current: 1, size: flat.length || 10, total: flat.length }"
        :pagination-options="{ hideOnSinglePage: true }"
      >
        <el-table-column prop="deptName" label="部门名称" min-width="280" fixed="left"
          ><template #default="{ row }"
            ><span class="primary-text">{{ row.deptName }}</span></template
          ></el-table-column
        >
        <el-table-column prop="deptCode" label="部门编码" min-width="170"
          ><template #default="{ row }"
            ><span class="code-text">{{ row.deptCode }}</span></template
          ></el-table-column
        >
        <el-table-column prop="leaderUserId" label="负责人ID" width="110" align="center"
          ><template #default="{ row }">{{ row.leaderUserId || '-' }}</template></el-table-column
        >
        <el-table-column prop="sortOrder" label="排序" width="90" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center"
          ><template #default="{ row }"
            ><el-tag :type="row.status === 1 ? 'success' : 'info'" round>{{
              row.status === 1 ? '启用' : '停用'
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip
          ><template #default="{ row }">{{ row.remark || '-' }}</template></el-table-column
        >
        <el-table-column label="操作" width="150" fixed="right" align="center"
          ><template #default="{ row }"
            ><el-button v-auth="'system:dept:edit'" link type="primary" @click="openDialog(row)"
              >编辑</el-button
            ><el-button v-auth="'system:dept:edit'" link type="danger" @click="remove(row)"
              >删除</el-button
            ></template
          ></el-table-column
        >
      </ArtTable>
    </el-card>
    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑部门' : '新增部门'"
      width="480px"
      destroy-on-close
      ><el-form :model="form" label-width="90px">
        <el-form-item label="上级部门"
          ><el-tree-select
            v-model="form.parentId"
            :data="deptOptions"
            check-strictly
            :render-after-expand="false"
            style="width: 100%"
        /></el-form-item>
        <el-form-item label="部门名称"><el-input v-model="form.deptName" /></el-form-item
        ><el-form-item label="部门编码"
          ><el-input v-model="form.deptCode" :disabled="!!form.id"
        /></el-form-item>
        <el-form-item label="排序"
          ><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item
        ><el-form-item label="备注"
          ><el-input v-model="form.remark" type="textarea" :rows="3"
        /></el-form-item>
        <el-form-item label="状态"
          ><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item
      ></el-form>
      <template #footer
        ><el-button @click="dialogVisible = false">取消</el-button
        ><el-button type="primary" @click="save">保存</el-button></template
      >
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { analysisDel, analysisGet, analysisPost, analysisPut } from '@/api/yunlan'
  defineOptions({ name: 'SystemDepts' })
  const flat = ref<any[]>([]),
    tree = ref<any[]>([]),
    allDepts = ref<any[]>([]),
    loading = ref(false),
    dialogVisible = ref(false),
    form = reactive<Record<string, any>>({}),
    query = reactive<{ keyword: string; status?: number }>({ keyword: '' })
  const makeTree = (list: any[], option = false) => {
    const map = new Map<number, any>()
    list.forEach((d) =>
      map.set(
        d.id,
        option ? { value: d.id, label: d.deptName, children: [] } : { ...d, children: [] }
      )
    )
    const roots: any[] = []
    list.forEach((d) => {
      const n = map.get(d.id),
        p = map.get(d.parentId)
      if (p) p.children.push(n)
      else roots.push(n)
    })
    return roots
  }
  const deptOptions = computed(() => [
    { value: 0, label: '无（顶级部门）' },
    ...makeTree(
      allDepts.value.filter((d) => d.id !== form.id),
      true
    )
  ])
  const load = async () => {
    loading.value = true
    try {
      flat.value = await analysisGet('/api/system/depts', {
        keyword: query.keyword || undefined,
        status: query.status
      })
      tree.value = makeTree(flat.value)
    } finally {
      loading.value = false
    }
  }
  const search = () => load(),
    reset = () => {
      query.keyword = ''
      query.status = undefined
      load()
    }
  const openDialog = (row?: any) => {
    Object.keys(form).forEach((k) => delete form[k])
    Object.assign(form, row ?? { parentId: 0, sortOrder: 0, status: 1 })
    dialogVisible.value = true
  }
  const save = async () => {
    if (!form.deptName || !form.deptCode) {
      ElMessage.warning('部门名称和编码不能为空')
      return
    }
    if (form.id) await analysisPut(`/api/system/depts/${form.id}`, form)
    else await analysisPost('/api/system/depts', form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    allDepts.value = await analysisGet('/api/system/depts')
    load()
  }
  const remove = async (row: any) => {
    await ElMessageBox.confirm(`确认删除部门「${row.deptName}」？`, '删除确认', { type: 'warning' })
    await analysisDel(`/api/system/depts/${row.id}`)
    ElMessage.success('已删除')
    allDepts.value = await analysisGet('/api/system/depts')
    load()
  }
  onMounted(async () => {
    allDepts.value = await analysisGet('/api/system/depts')
    load()
  })
</script>
<style scoped lang="scss">
  @use './system-list';
</style>
