import type { BackendMenu } from '@/api/system-manage'

const PATH_ALIASES: Record<string, string[]> = {
  '/targets/manage': ['/targets/'],
  '/reports/center': ['/reports/'],
  '/data/jobs': ['/data/job-log'],
  '/system/users': ['/system/user'],
  '/system/roles': ['/system/role'],
  '/system/depts': ['/system/dept'],
  '/system/menus': ['/system/menu'],
  '/system/logs': ['/system/operation-log', '/system/login-log']
}

export function collectBackendPaths(menus: BackendMenu[]): Set<string> {
  const paths = new Set<string>()
  const visit = (items: BackendMenu[]) => {
    items.forEach((item) => {
      if (item.path) paths.add(item.path)
      if (item.children?.length) visit(item.children)
    })
  }
  visit(menus)
  return paths
}

export function isBackendPathAllowed(path: string, allowed: Set<string>): boolean {
  if (allowed.has(path)) return true
  const candidates = PATH_ALIASES[path]
  return (
    candidates?.some((candidate) =>
      candidate.endsWith('/')
        ? [...allowed].some((allowedPath) => allowedPath.startsWith(candidate))
        : allowed.has(candidate)
    ) === true
  )
}

export function hasRoutePermissions(
  required: string[] | undefined,
  requiredAny: string[] | undefined,
  granted: Set<string>
): boolean {
  if (required?.some((permission) => !granted.has(permission))) return false
  if (requiredAny?.length && !requiredAny.some((permission) => granted.has(permission)))
    return false
  return true
}
