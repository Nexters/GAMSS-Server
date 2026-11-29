export type PaymentPlatform = 'APPLE' | 'GOOGLE'
export type PaymentEnvironment = 'PRODUCTION' | 'SANDBOX'
export type PaymentStatus = 'NORMAL' | 'PARTIALLY_REFUNDED' | 'REFUNDED' | 'CONSUME_PENDING'

export interface Payment {
  id: number
  memberId: number | null
  platform: PaymentPlatform
  environment: PaymentEnvironment
  status: PaymentStatus
  productId: string
  quantity: number
  grantedTokens: number
  refundedTokens: number
  storeTransactionKey: string
  storeOrderId: string | null
  purchasedAt: string
  consumedAt: string | null
}

export interface PaymentPage {
  content: Payment[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface SalesTally {
  paymentCount: number
  quantity: number
  grantedTokens: number
  refundedTokens: number
}

export interface PaymentSalesStats {
  total: SalesTally
  products: { productId: string; tally: SalesTally }[]
  daily: { date: string; tally: SalesTally }[]
}

export const PLATFORM_LABEL: Record<PaymentPlatform, string> = {
  APPLE: 'App Store',
  GOOGLE: 'Google Play',
}

export const ENVIRONMENT_LABEL: Record<PaymentEnvironment, string> = {
  PRODUCTION: '실결제',
  SANDBOX: 'Sandbox',
}

export const STATUS_LABEL: Record<PaymentStatus, string> = {
  NORMAL: '정상',
  PARTIALLY_REFUNDED: '부분 환불',
  REFUNDED: '전액 환불',
  CONSUME_PENDING: 'consume 대기',
}
