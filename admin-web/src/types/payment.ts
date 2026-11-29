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

export const STATUS_META: Record<PaymentStatus, { label: string; hint: string; dot: string; className: string }> = {
  NORMAL: {
    label: '정상',
    hint: '지급한 토큰을 그대로 쓰고 있습니다.',
    dot: 'bg-emerald-500',
    className: 'bg-emerald-50 text-emerald-700 ring-emerald-600/10',
  },
  PARTIALLY_REFUNDED: {
    label: '부분 환불',
    hint: '지급한 토큰 중 일부를 회수했습니다.',
    dot: 'bg-amber-500',
    className: 'bg-amber-50 text-amber-700 ring-amber-600/15',
  },
  REFUNDED: {
    label: '전액 환불',
    hint: '지급한 토큰을 모두 회수했습니다.',
    dot: 'bg-rose-500',
    className: 'bg-rose-50 text-rose-700 ring-rose-600/10',
  },
  CONSUME_PENDING: {
    label: '소진 처리 대기',
    hint: 'Google 에 구매 소진(consume)을 아직 알리지 못했습니다. 재시도 배치가 처리하고, 오래 남으면 Google 이 자동 환불합니다.',
    dot: 'bg-sky-500',
    className: 'bg-sky-50 text-sky-700 ring-sky-600/15',
  },
}

export const PAYMENT_STATUSES = Object.keys(STATUS_META) as PaymentStatus[]

/** "token_300000" → "30만 토큰". 규칙에 맞지 않는 ID 는 그대로 보여 준다. */
export function productLabel(productId: string): string {
  const tokens = productTokens(productId)
  if (tokens === Number.MAX_SAFE_INTEGER) {
    return productId
  }
  return `${formatTokens(tokens)} 토큰`
}

/** 1,000,000 → "100만", 2,166,666 → "216.7만", 9,999 → "9,999". 만 단위 아래는 반올림한다. */
export function formatTokens(amount: number): string {
  if (Math.abs(amount) < 10_000) {
    return amount.toLocaleString()
  }
  return `${(Math.round(amount / 1_000) / 10).toLocaleString()}만`
}

/** 상품 ID 의 토큰 양. 규칙에 맞지 않으면 맨 뒤로 보낸다. */
export function productTokens(productId: string): number {
  const match = /^token_(\d+)$/.exec(productId)
  return match ? Number(match[1]) : Number.MAX_SAFE_INTEGER
}
