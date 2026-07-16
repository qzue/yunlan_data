<template>
  <div class="system-list-page art-full-height">
    <div class="system-search art-card-xs"
      ><el-form :model="query" inline @submit.prevent="search">
        <el-form-item label="权限信息"
          ><el-input
            v-model="query.keyword"
            clearable
            placeholder="名称 / 权限编码 / 路由"
            style="width: 270px"
            @keyup.enter="search"
        /></el-form-item>
        <el-form-item label="权限类型"
          ><el-select
            v-model="query.permissionType"
            clearable
            placeholder="全部类型"
            style="width: 140px"
            ><el-option label="目录" value="DIR" /><el-option label="菜单" value="MENU" /><el-option
              label="按钮"
              value="BUTTON" /><el-option label="接口" value="API" /></el-select
        ></el-form-item>
        <el-form-item label="状态"
          ><el-select v-model="query.status" clearable placeholder="全部状态" style="width: 130px"
            ><el-option label="启用" :value="1" /><el-option label="禁用" :value="0" /></el-select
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
            ><div><strong>权限列表</strong><small> 角色授权请前往角色管理</small></div></div
          ></template
        ></ArtTableHeader
      >
      <div class="system-table-actions"
        ><el-button v-auth="'system:menu:edit'" type="primary" @click="openDialog()"
          ><ArtSvgIcon icon="ri:add-line" class="mr-1" />新增权限</el-button
        ></div
      >
      <ArtTable
        :data="tree"
        :loading="loading"
        row-key="id"
        default-expand-all
        :tree-props="{ children: 'children' }"
        :pagination="{ current: 1, size: total || 10, total }"
        :pagination-options="{ hideOnSinglePage: true }"
      >
        <el-table-column prop="permissionName" label="权限名称" min-width="250" fixed="left"
          ><template #default="{ row }"
            ><span class="primary-text">{{ row.permissionName }}</span></template
          ></el-table-column
        >
        <el-table-column
          prop="permissionCode"
          label="权限编码"
          min-width="280"
          show-overflow-tooltip
          ><template #default="{ row }"
            ><span v-if="row.permissionCode" class="code-text">{{ row.permissionCode }}</span
            ><span v-else>-</span></template
          ></el-table-column
        >
        <el-table-column prop="permissionType" label="类型" width="100" align="center"
          ><template #default="{ row }"
            ><el-tag :type="typeConfig[row.permissionType]?.type || 'info'" effect="light">{{
              typeConfig[row.permissionType]?.name || row.permissionType
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column prop="path" label="路由路径" min-width="210" show-overflow-tooltip
          ><template #default="{ row }">{{ row.path || '-' }}</template></el-table-column
        >
        <el-table-column prop="component" label="组件" min-width="210" show-overflow-tooltip
          ><template #default="{ row }">{{ row.component || '-' }}</template></el-table-column
        >
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center"
          ><template #default="{ row }"
            ><el-tag :type="row.status === 1 ? 'success' : 'info'" round>{{
              row.status === 1 ? '启用' : '禁用'
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column label="操作" width="150" fixed="right" align="center"
          ><template #default="{ row }"
            ><el-button v-auth="'system:menu:edit'" link type="primary" @click="openDialog(row)"
              >编辑</el-button
            ><el-button v-auth="'system:menu:edit'" link type="danger" @click="remove(row)"
              >删除</el-button
            ></template
          ></el-table-column
        >
      </ArtTable>
    </el-card>
    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑权限' : '新增权限'"
      width="560px"
      destroy-on-close
    >
      <el-form :model="form" label-width="92px">
        <el-form-item label="权限名称" required
          ><el-input v-model="form.permissionName" maxlength="64"
        /></el-form-item>
        <el-form-item label="权限编码" required
          ><el-input
            v-model="form.permissionCode"
            placeholder="例如 system:notice:view"
            maxlength="128"
        /></el-form-item>
        <el-form-item label="权限类型" required
          ><el-radio-group v-model="form.permissionType"
            ><el-radio-button label="DIR" value="DIR">目录</el-radio-button
            ><el-radio-button label="MENU" value="MENU">菜单</el-radio-button
            ><el-radio-button label="BUTTON" value="BUTTON">按钮</el-radio-button
            ><el-radio-button label="API" value="API">接口</el-radio-button></el-radio-group
          ></el-form-item
        >
        <el-form-item label="上级权限"
          ><el-tree-select
            v-model="form.parentId"
            :data="permissionOptions"
            check-strictly
            default-expand-all
            :render-after-expand="false"
            style="width: 100%"
        /></el-form-item>
        <el-form-item label="路由路径"
          ><el-input v-model="form.path" placeholder="目录/菜单可填写，如 /system/notice"
        /></el-form-item>
        <el-form-item label="组件路径"
          ><el-input v-model="form.component" placeholder="菜单可填写，如 system/notice"
        /></el-form-item>
        <el-form-item label="图标"
          ><el-input v-model="form.icon" placeholder="例如 ri:settings-3-line"
        /></el-form-item>
        <el-form-item label="排序"
          ><el-input-number v-model="form.sortOrder" :min="0" :max="9999"
        /></el-form-item>
        <el-form-item label="显示"
          ><el-switch v-model="form.visible" :active-value="1" :inactive-value="0"
        /></el-form-item>
        <el-form-item label="状态"
          ><el-switch v-model="form.status" :active-value="1" :inactive-value="0"
        /></el-form-item>
      </el-form>
      <template #footer
        ><el-button @click="dialogVisible = false">取消</el-button
        ><el-button type="primary" :loading="saving" @click="save">保存</el-button></template
      >
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { analysisDel, analysisGet, analysisPost, analysisPut } from '@/api/yunlan'
  defineOptions({ name: 'SystemMenus' })
  const tree = ref<any[]>([]),
    allPermissions = ref<any[]>([]),
    total = ref(0),
    loading = ref(false),
    dialogVisible = ref(false),
    saving = ref(false),
    form = reactive<Record<string, any>>({}),
    query = reactive<{ keyword: string; permissionType?: string; status?: number }>({ keyword: '' })
  const typeConfig: Record<
    string,
    { name: string; type: '' | 'success' | 'warning' | 'danger' | 'info' }
  > = {
    DIR: { name: '目录', type: 'info' },
    MENU: { name: '菜单', type: 'success' },
    BUTTON: { name: '按钮', type: 'warning' },
    API: { name: '接口', type: 'danger' }
  }
  const makeTree = (flat: any[], options = false) => {
    const map = new Map<number, any>()
    flat.forEach((p: any) =>
      map.set(
        p.id,
        options
          ? { value: p.id, label: `${p.permissionName}（${p.permissionCode}）`, children: [] }
          : { ...p, children: [] }
      )
    )
    const roots: any[] = []
    flat.forEach((p: any) => {
      const node = map.get(p.id),
        parent = map.get(p.parentId)
      if (parent) parent.children.push(node)
      else roots.push(node)
    })
    return roots
  }
  const permissionOptions = computed(() => [
    { value: 0, label: '无（顶级权限）' },
    ...makeTree(
      allPermissions.value.filter((p) => p.id !== form.id),
      true
    )
  ])
  const load = async () => {
    loading.value = true
    try {
      const flat = await analysisGet('/api/system/permissions', {
        keyword: query.keyword || undefined,
        permissionType: query.permissionType,
        status: query.status
      })
      total.value = flat.length
      tree.value = makeTree(flat)
    } finally {
      loading.value = false
    }
  }
  const search = () => load(),
    reset = () => {
      query.keyword = ''
      query.permissionType = undefined
      query.status = undefined
      load()
    }
  const openDialog = (row?: any) => {
    Object.keys(form).forEach((k) => delete form[k])
    Object.assign(
      form,
      row ?? {
        permissionName: '',
        permissionCode: '',
        permissionType: 'MENU',
        parentId: 0,
        path: '',
        component: '',
        icon: '',
        sortOrder: 0,
        visible: 1,
        status: 1
      }
    )
    dialogVisible.value = true
  }
  const save = async () => {
    if (!form.permissionName?.trim() || !form.permissionCode?.trim()) {
      ElMessage.warning('权限名称和权限编码不能为空')
      return
    }
    saving.value = true
    try {
      if (form.id) await analysisPut(`/api/system/permissions/${form.id}`, form)
      else await analysisPost('/api/system/permissions', form)
      ElMessage.success('权限已保存')
      dialogVisible.value = false
      allPermissions.value = await analysisGet('/api/system/permissions')
      load()
    } finally {
      saving.value = false
    }
  }
  const remove = async (row: any) => {
    await ElMessageBox.confirm(
      `确认删除权限「${row.permissionName}」？存在下级或仍被角色使用时将无法删除。`,
      '删除权限',
      { type: 'warning', confirmButtonText: '确认删除' }
    )
    await analysisDel(`/api/system/permissions/${row.id}`)
    ElMessage.success('权限已删除')
    allPermissions.value = await analysisGet('/api/system/permissions')
    load()
  }
  onMounted(async () => {
    allPermissions.value = await analysisGet('/api/system/permissions')
    load()
  })
</script>
<style scoped lang="scss">
  @use './system-list';
</style>
