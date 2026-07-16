import { AppRouteRecord } from '@/types/router'
import { yunlanRoutes } from './yunlan'

/**
 * 导出所有模块化路由
 * 云揽数据统计平台：业务菜单全部由 yunlan.ts（boards 配置注册表）生成，
 * 模板演示菜单已移除（原 dashboard/template/widgets/examples 等）。
 */
export const routeModules: AppRouteRecord[] = [...yunlanRoutes]
