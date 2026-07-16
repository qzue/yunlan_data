import { AppRouteRecord } from '@/types/router'
import { boardModules } from '@/views/yunlan/boards'

const MODULE_VIEW_PERMISSIONS: Record<string, string> = {
  Sales: 'analysis:sales:view',
  Orders: 'analysis:orders:view',
  Leads: 'analysis:leads:view',
  Customers: 'analysis:customers:view',
  Channels: 'analysis:channels:view',
  Products: 'analysis:products:view',
  Teams: 'analysis:teams:view',
  Regions: 'analysis:regions:view',
  Funnels: 'analysis:funnels:view',
  Refunds: 'analysis:refunds:view',
  Targets: 'analysis:targets:view',
  Reports: 'analysis:reports:view',
  Metrics: 'analysis:metrics:view'
}

const PAGE_VIEW_PERMISSIONS: Record<string, string> = {
  'Cockpit.CockpitOverview': 'analysis:dashboard:view',
  'Cockpit.CockpitRealtime': 'analysis:realtime:view',
  'Cockpit.CockpitBigscreen': 'analysis:bigscreen:view',
  'DataCenter.DataImport': 'data:import:view',
  'DataCenter.DataQuality': 'data:quality:view',
  'DataCenter.DataJobs': 'data:job:view',
  'System.SystemUsers': 'system:user:view',
  'System.SystemRoles': 'system:role:view',
  'System.SystemDepts': 'system:dept:view',
  'System.SystemMenus': 'system:menu:view'
}

/**
 * 云揽数据统计平台业务路由：由 boards.ts 配置注册表生成。
 * 配置驱动页面统一使用 /yunlan/board/index 组件，靠 meta.boardKey 区分；
 * 菜单可见性使用模板自带的 meta.roles 过滤（与后端角色编码一致）。
 */
export const yunlanRoutes: AppRouteRecord[] = boardModules.map((mod) => {
  const children: AppRouteRecord[] = mod.pages.map((page) => {
    const boardKey = `${mod.name}.${page.name}`
    const requiredPermission = PAGE_VIEW_PERMISSIONS[boardKey] ?? MODULE_VIEW_PERMISSIONS[mod.name]
    const isLogsPage = boardKey === 'System.SystemLogs'

    return {
      path: page.path,
      name: page.name,
      component: page.component ?? '/yunlan/board/index',
      meta: {
        title: page.title,
        keepAlive: false,
        roles: mod.roles,
        boardKey,
        isFullPage: page.fullPage === true,
        requiredPermissions: requiredPermission ? [requiredPermission] : undefined,
        requiredAnyPermissions: isLogsPage
          ? ['system:oplog:view', 'system:loginlog:view']
          : undefined
      }
    }
  })

  // 个人中心属于登录用户通用页面，不应依赖“系统管理”菜单权限。
  if (mod.name === 'System') {
    children.push({
      path: 'user-center',
      name: 'UserCenter',
      component: '/system/user-center',
      meta: {
        title: 'menus.system.userCenter',
        icon: 'ri:user-line',
        isHide: true,
        isHideTab: true,
        keepAlive: true,
        alwaysAvailable: true
      }
    })
  }

  return {
    name: mod.name,
    path: mod.path,
    component: '/index/index',
    meta: {
      title: mod.title,
      icon: mod.icon,
      roles: mod.roles
    },
    children
  }
})
