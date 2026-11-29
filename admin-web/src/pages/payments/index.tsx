import { Suspense, lazy, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { Skeleton } from '@/components/ui/skeleton'
import { Select } from '@/components/ui/select'
import { PageHeader } from '@/components/page-header'
import { SectionTitle } from '@/components/section-title'
import { PaymentList } from './payment-list'
import { readPaymentQuery, toSearchParams, type PaymentQuery } from './payment-query'

// 차트(recharts)는 무거워서 지연 로드해 초기 번들에서 제외한다.
const SalesStats = lazy(() => import('./sales-stats').then((m) => ({ default: m.SalesStats })))

export function PaymentsPage() {
  const [days, setDays] = useState(30)
  const [searchParams, setSearchParams] = useSearchParams()
  const query = readPaymentQuery(searchParams)

  // 조건이 바뀌면 첫 페이지부터 본다.
  const change = (patch: Partial<PaymentQuery>) => setSearchParams(toSearchParams({ ...query, ...patch, page: 1 }))
  const goToPage = (page: number) => setSearchParams(toSearchParams({ ...query, page }))

  return (
    <div className="space-y-8">
      <PageHeader
        title="결제 관리"
        description="매출과 판매 추이를 보고 스토어 결제를 찾습니다. 고객 문의는 주문 ID 나 거래 ID 로 결제를 찾습니다."
        actions={
          <Select value={String(days)} onChange={(e) => setDays(Number(e.target.value))} className="w-28" aria-label="판매 현황 기간">
            <option value="7">최근 7일</option>
            <option value="30">최근 30일</option>
            <option value="90">최근 90일</option>
          </Select>
        }
      />

      <section className="space-y-4">
        <SectionTitle
          title="판매 현황"
          description={`최근 ${days}일 실결제(Sandbox 제외). 매출은 정가 x 수량이라 스토어 수수료와 할인이 빠지지 않았고, 정산액은 스토어 보고서가 기준입니다.`}
        />
        <Suspense fallback={<Skeleton className="h-[392px]" />}>
          <SalesStats days={days} selectedProduct={query.productId} onSelectProduct={(productId) => change({ productId })} />
        </Suspense>
      </section>

      <section className="space-y-4">
        <SectionTitle title="결제 내역" description="최신 구매순입니다. 행을 누르면 결제 상세와 전체 ID 를 봅니다." />
        <PaymentList query={query} onChange={change} onPage={goToPage} />
      </section>
    </div>
  )
}
