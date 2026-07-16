<template>
  <div class="system-list-page art-full-height">
    <div class="system-search art-card-xs"
      ><el-form :model="query" inline @submit.prevent="search">
        <el-form-item label="角色信息"
          ><el-input
            v-model="query.keyword"
            clearable
            placeholder="角色名称 / 编码 / 备注"
            style="width: 240px"
            @keyup.enter="search"
        /></el-form-item>
        <el-form-item label="数据权限"
          ><el-select
            v-model="query.dataScope"
            clearable
            placeholder="全部范围"
            style="width: 170px"
            ><el-option
              v-for="(name, id) in scopeNames"
              :key="id"
              :label="name"
              :value="Number(id)" /></el-select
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
            ><div
              ><strong>角色列表</strong><small> 点击“配置权限”调整菜单与数据范围</small></div
            ></div
          ></template
        ></ArtTableHeader
      >
      <div class="system-table-actions">
        <el-button v-auth="'system:role:edit'" type="primary" @click="openRoleDialog()"
          ><ArtSvgIcon icon="ri:add-line" class="mr-1" />新增角色</el-button
        >
      </div>
      <ArtTable
        :data="roles"
        :loading="loading"
        :pagination="{ current: 1, size: roles.length || 10, total: roles.length }"
        :pagination-options="{ hideOnSinglePage: true }"
      >
        <el-table-column label="角色" min-width="210"
          ><template #default="{ row }"
            ><div class="identity-cell"
              ><span class="identity-avatar"><ArtSvgIcon icon="ri:shield-user-line" /></span
              ><div
                ><div class="primary-text">{{ row.roleName }}</div
                ><div class="secondary-text">{{ row.roleCode }}</div></div
              ></div
            ></template
          ></el-table-column
        >
        <el-table-column label="数据权限" min-width="170"
          ><template #default="{ row }"
            ><el-tag effect="plain">{{ scopeNames[row.dataScope] || '未知' }}</el-tag></template
          ></el-table-column
        >
        <el-table-column prop="roleType" label="角色类型" width="110" align="center"
          ><template #default="{ row }"
            ><el-tag :type="row.roleType === 1 ? 'warning' : 'info'" effect="plain">{{
              row.roleType === 1 ? '内置' : '自定义'
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column prop="sortOrder" label="排序" width="90" align="center" />
        <el-table-column prop="remark" label="备注" min-width="240" show-overflow-tooltip
          ><template #default="{ row }">{{ row.remark || '-' }}</template></el-table-column
        >
        <el-table-column prop="status" label="状态" width="90" align="center"
          ><template #default="{ row }"
            ><el-tag :type="row.status === 1 ? 'success' : 'info'" round>{{
              row.status === 1 ? '启用' : '禁用'
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column label="操作" width="240" fixed="right" align="center"
          ><template #default="{ row }"
            ><el-button
              v-if="canConfigurePermissions"
              link
              type="primary"
              :disabled="row.roleType === 1"
              :title="row.roleType === 1 ? '内置角色不可修改' : '编辑角色'"
              @click="openRoleDialog(row)"
              >编辑</el-button
            ><el-button
              v-auth="'system:role:edit'"
              link
              type="primary"
              :disabled="row.roleType === 1"
              :title="row.roleType === 1 ? '内置角色权限由系统维护' : '配置权限'"
              @click="selectRole(row)"
              >配置权限</el-button
            ><el-button
              v-auth="'system:role:edit'"
              link
              type="danger"
              :disabled="row.roleType === 1"
              :title="row.roleType === 1 ? '内置角色不能删除' : '删除角色'"
              @click="removeRole(row)"
              >删除</el-button
            ></template
          ></el-table-column
        >
      </ArtTable>
    </el-card>
    <el-dialog
      v-model="roleDialogVisible"
      :title="roleForm.id ? '编辑角色' : '新增角色'"
      width="500px"
      destroy-on-close
    >
      <el-form :model="roleForm" label-width="90px">
        <el-form-item label="角色名称" required
          ><el-input v-model="roleForm.roleName" maxlength="64"
        /></el-form-item>
        <el-form-item label="角色编码" required
          ><el-input
            v-model="roleForm.roleCode"
            :disabled="roleForm.roleType === 1"
            placeholder="例如 SALES_SUPPORT"
            maxlength="64"
        /></el-form-item>
        <el-form-item label="数据权限"
          ><el-select v-model="roleForm.dataScope" style="width: 100%"
            ><el-option
              v-for="(name, id) in scopeNames"
              :key="id"
              :label="name"
              :value="Number(id)" /></el-select
        ></el-form-item>
        <el-form-item label="排序"
          ><el-input-number v-model="roleForm.sortOrder" :min="0" :max="9999"
        /></el-form-item>
        <el-form-item label="备注"
          ><el-input
            v-model="roleForm.remark"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
        /></el-form-item>
        <el-form-item label="状态"
          ><el-switch v-model="roleForm.status" :active-value="1" :inactive-value="0"
        /></el-form-item>
      </el-form>
      <template #footer
        ><el-button @click="roleDialogVisible = false">取消</el-button
        ><el-button type="primary" :loading="roleSaving" @click="saveRole"
          >保存</el-button
        ></template
      >
    </el-dialog>
    <el-drawer
      v-model="drawerVisible"
      :title="`配置权限 · ${current?.roleName ?? ''}`"
      size="460px"
    >
      <el-alert
        title="权限修改后，相关用户下一次请求时生效"
        type="info"
        show-icon
        :closable="false"
        class="mb-4"
      />
      <el-form label-width="86px"
        ><el-form-item label="数据权限"
          ><el-select v-model="dataScope" style="width: 100%"
            ><el-option
              v-for="(name, id) in scopeNames"
              :key="id"
              :label="name"
              :value="Number(id)" /></el-select></el-form-item
      ></el-form>
      <el-divider content-position="left">菜单与按钮权限</el-divider>
      <el-tree
        ref="treeRef"
        :data="permTree"
        node-key="id"
        show-checkbox
        default-expand-all
        :props="{ label: 'permissionName', children: 'children' }"
      />
      <template #footer
        ><el-button @click="drawerVisible = false">取消</el-button
        ><el-button v-auth="'system:role:edit'" type="primary" :loading="saving" @click="save"
          >保存配置</el-button
        ></template
      >
    </el-drawer>
  </div>
</template>
<script setup lang="ts">
  import { computed, onMounted, reactive, ref, nextTick } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { analysisDel, analysisGet, analysisPost, analysisPut } from '@/api/yunlan'
  import { useUserStore } from '@/store/modules/user'
  defineOptions({ name: 'SystemRoles' })
  const userStore = useUserStore()
  const permissions = computed(() => new Set(userStore.getUserInfo.buttons ?? []))
  const canViewPermissions = computed(() => permissions.value.has('system:menu:view'))
  const canConfigurePermissions = computed(
    () => permissions.value.has('system:role:edit') && canViewPermissions.value
  )
  const roles = ref<any[]>([]),
    permTree = ref<any[]>([]),
    loading = ref(false),
    saving = ref(false),
    drawerVisible = ref(false),
    current = ref<any>(null),
    dataScope = ref(1),
    treeRef = ref()
  let leafIds = new Set<number>()
  const roleDialogVisible = ref(false),
    roleSaving = ref(false),
    roleForm = reactive<Record<string, any>>({})
  const scopeNames: Record<number, string> = {
    1: '全部数据',
    2: '本部门及下级',
    3: '本部门',
    4: '仅本人',
    5: '自定义部门'
  }
  const query = reactive<{ keyword: string; dataScope?: number; status?: number }>({ keyword: '' })
  const buildTree = (flat: any[]) => {
    const map = new Map<number, any>()
    flat.forEach((p) => map.set(p.id, { ...p, children: [] }))
    const roots: any[] = []
    leafIds = new Set()
    map.forEach((n) => {
      const p = map.get(n.parentId)
      if (p) p.children.push(n)
      else roots.push(n)
    })
    map.forEach((n) => {
      if (!n.children.length) leafIds.add(n.id)
    })
    return roots
  }
  const load = async () => {
    loading.value = true
    try {
      const roleData = await analysisGet('/api/system/roles', {
        keyword: query.keyword || undefined,
        dataScope: query.dataScope,
        status: query.status
      })
      roles.value = roleData
      if (canViewPermissions.value) {
        const permData = await analysisGet('/api/system/permissions')
        permTree.value = buildTree(permData)
      } else {
        permTree.value = []
      }
    } finally {
      loading.value = false
    }
  }
  const search = () => load()
  const reset = () => {
    query.keyword = ''
    query.dataScope = undefined
    query.status = undefined
    load()
  }
  const openRoleDialog = (row?: any) => {
    if (row?.roleType === 1) return
    Object.keys(roleForm).forEach((k) => delete roleForm[k])
    Object.assign(
      roleForm,
      row ?? {
        roleCode: '',
        roleName: '',
        roleType: 2,
        dataScope: 4,
        sortOrder: 0,
        status: 1,
        remark: ''
      }
    )
    roleDialogVisible.value = true
  }
  const saveRole = async () => {
    if (!roleForm.roleName?.trim() || !roleForm.roleCode?.trim()) {
      ElMessage.warning('角色名称和角色编码不能为空')
      return
    }
    roleSaving.value = true
    try {
      if (roleForm.id) await analysisPut(`/api/system/roles/${roleForm.id}`, roleForm)
      else await analysisPost('/api/system/roles', roleForm)
      ElMessage.success('角色已保存')
      roleDialogVisible.value = false
      load()
    } finally {
      roleSaving.value = false
    }
  }
  const removeRole = async (row: any) => {
    await ElMessageBox.confirm(`确认删除自定义角色「${row.roleName}」？`, '删除角色', {
      type: 'warning',
      confirmButtonText: '确认删除'
    })
    await analysisDel(`/api/system/roles/${row.id}`)
    ElMessage.success('角色已删除')
    load()
  }
  const selectRole = async (row: any) => {
    if (row.roleType === 1 || !canConfigurePermissions.value) return
    current.value = row
    dataScope.value = row.dataScope
    drawerVisible.value = true
    const ids: number[] = await analysisGet(`/api/system/roles/${row.id}/permissions`)
    await nextTick()
    treeRef.value?.setCheckedKeys(ids.filter((id) => leafIds.has(id)))
  }
  const save = async () => {
    if (!current.value) return
    saving.value = true
    try {
      await analysisPut(`/api/system/roles/${current.value.id}/permissions`, {
        permissionIds: [...treeRef.value.getCheckedKeys(), ...treeRef.value.getHalfCheckedKeys()],
        dataScope: dataScope.value
      })
      ElMessage.success('权限配置已保存')
      drawerVisible.value = false
      load()
    } finally {
      saving.value = false
    }
  }
  onMounted(load)
</script>
<style scoped lang="scss">
  @use './system-list';
</style>
