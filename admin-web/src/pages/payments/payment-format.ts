import type { Payment } from '@/types/payment'

/** "11. 29. 21:25" (KST). 목록은 같은 해가 대부분이라 연도를 뺀다. */
export function shortDateTime(iso: string): string {
  return new Date(iso).toLocaleString('ko-KR', {
    timeZone: 'Asia/Seoul',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false,
  })
}

/** 고객이 들고 오는 ID. Google 은 거래 키가 purchaseToken 해시라 주문 ID 를 먼저 보여 준다. */
export function storeIdOf(payment: Payment): string {
  return payment.storeOrderId ?? payment.storeTransactionKey
}
