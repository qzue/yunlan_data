import request from '@/utils/http'

/** 云揽分析平台通用请求 */
export function analysisGet<T = any>(url: string, params?: Record<string, any>) {
  return request.get<T>({ url, params })
}

export function analysisPost<T = any>(url: string, data?: Record<string, any>) {
  return request.post<T>({ url, data })
}

export function analysisPut<T = any>(url: string, data?: Record<string, any>) {
  return request.put<T>({ url, data })
}

export function analysisDel<T = any>(url: string) {
  return request.del<T>({ url })
}

/** Excel 导出：使用 HttpOnly 会话 Cookie 拉取 blob 并触发下载。 */
export async function downloadExcel(
  url: string,
  params: Record<string, any> = {},
  fallbackName = '导出.xlsx'
) {
  const query = Object.entries(params)
    .filter(([, v]) => v !== undefined && v !== null && v !== '')
    .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(String(v))}`)
    .join('&')
  const fullUrl = query ? `${url}?${query}` : url
  const res = await fetch(fullUrl, { credentials: 'same-origin' })
  if (!res.ok) {
    const body = await res.json().catch(() => null)
    throw new Error(body?.msg || `导出失败(${res.status})`)
  }
  const disposition = res.headers.get('Content-Disposition') || ''
  const match = disposition.match(/filename\*=utf-8''(.+?)(?:;|$)/)
  const filename = match ? decodeURIComponent(match[1]) : fallbackName
  const blob = await res.blob()
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = filename
  link.click()
  URL.revokeObjectURL(link.href)
}

/** 数值格式化 */
export function formatValue(value: unknown, format?: string): string {
  if (value === null || value === undefined || value === '') return '-'
  const num = Number(value)
  if (Number.isNaN(num)) return String(value)
  switch (format) {
    case 'money':
      return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
    case 'percent':
      return (num * 100).toFixed(2) + '%'
    case 'decimal':
      return num.toFixed(2)
    case 'int':
    default:
      return Math.round(num).toLocaleString('zh-CN')
  }
}
