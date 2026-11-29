import type { PaymentEnvironment, PaymentPlatform, PaymentStatus } from '@/types/payment'

/** 결제 목록 조건. URL 쿼리와 1:1 이라 회원 상세에서 링크로 넘어오거나 주소를 공유해도 같은 목록이 보인다. */
export interface PaymentQuery {
  from: string
  to: string
  platform: '' | PaymentPlatform
  status: '' | PaymentStatus
  environment: '' | PaymentEnvironment
  memberId: string
  storeId: string
  productId: string
  page: number
}

const TEXT_KEYS = ['from', 'to', 'platform', 'status', 'environment', 'memberId', 'storeId', 'productId'] as const

export function readPaymentQuery(params: URLSearchParams): PaymentQuery {
  return {
    from: params.get('from') ?? '',
    to: params.get('to') ?? '',
    platform: (params.get('platform') ?? '') as PaymentQuery['platform'],
    status: (params.get('status') ?? '') as PaymentQuery['status'],
    environment: (params.get('environment') ?? '') as PaymentQuery['environment'],
    memberId: params.get('memberId') ?? '',
    storeId: params.get('storeId') ?? '',
    productId: params.get('productId') ?? '',
    page: Math.max(1, Number(params.get('page') ?? '1') || 1),
  }
}

/** 화면 주소용. 빈 조건과 첫 페이지는 남기지 않는다. */
export function toSearchParams(query: PaymentQuery): URLSearchParams {
  const params = new URLSearchParams()
  TEXT_KEYS.forEach((key) => {
    const value = query[key].trim()
    if (value) {
      params.set(key, value)
    }
  })
  if (query.page > 1) {
    params.set('page', String(query.page))
  }
  return params
}

/** API 주소용. 서버는 기간 양끝을 함께 받으므로 한쪽만 고른 동안은 기간을 보내지 않는다. */
export function toApiUrl(query: PaymentQuery, pageSize: number): string {
  const params = toSearchParams({ ...query, page: 1 })
  if (!(query.from && query.to)) {
    params.delete('from')
    params.delete('to')
  }
  params.set('page', String(query.page - 1))
  params.set('size', String(pageSize))
  return `/api/admin/payments?${params.toString()}`
}

export const EMPTY_FILTERS: Omit<PaymentQuery, 'page'> = {
  from: '',
  to: '',
  platform: '',
  status: '',
  environment: '',
  memberId: '',
  storeId: '',
  productId: '',
}

export function hasFilter(query: PaymentQuery): boolean {
  return TEXT_KEYS.some((key) => query[key] !== '')
}
