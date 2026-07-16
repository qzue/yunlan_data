/**
 * 云揽平台业务配置（开源换皮/换行业只改这个文件）
 *
 * - BRAND_NAME：品牌名，用于大屏标题等业务页面
 * - PRODUCT_TERM：产品维度的行业称谓。数据模型本身是通用的（dim_product），
 *   这里只决定界面文案：教育行业用「课程」，电商用「商品」，SaaS 用「产品」……
 * - PRODUCT_FULL_TERM：菜单与页面标题里的完整称谓
 */
export const BRAND_NAME = '云揽'

export const PRODUCT_TERM = '课程'

export const PRODUCT_FULL_TERM = `${PRODUCT_TERM}产品`
