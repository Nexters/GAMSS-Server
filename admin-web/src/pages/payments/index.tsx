import { Suspense, lazy } from 'react'
import { PageHeader } from '@/components/page-header'
import { PaymentList } from './payment-list'

// 차트(recharts)는 무거워서 지연 로드해 초기 번들에서 제외한다.
const SalesStats = lazy(() => import('./sales-stats').then((m) => ({ default: m.SalesStats })))

export function PaymentsPage() {
  return (
    <div className="space-y-6">
      <PageHeader title="결제 내역" description="스토어 결제를 찾아보고 기간별 판매량을 봅니다." />
      <Suspense fallback={<div className="h-[420px]" />}>
        <SalesStats />
      </Suspense>
      <PaymentList />
    </div>
  )
}
