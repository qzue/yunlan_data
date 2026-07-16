const MUTATING_METHODS = new Set(['POST', 'PUT', 'PATCH', 'DELETE'])

/** 只有会改变服务端状态的请求才需要附带 CSRF Token。 */
export function isMutatingMethod(method?: string): boolean {
  return MUTATING_METHODS.has(method?.toUpperCase() ?? 'GET')
}
