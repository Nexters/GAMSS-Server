import { Suspense, lazy } from 'react'
import { useSearchParams } from 'react-router-dom'
import { Skeleton } from '@/components/ui/skeleton'
import { Select } from '@/components/ui/select'
import { PageHeader } from '@/components/page-header'
import { SectionTitle } from '@/components/section-title'
import { PaymentList } from './payment-list'
import { readPaymentQuery, toSearchParams, type PaymentQuery } from './payment-query'

// 차트(recharts)는 무거워서 지연 로드해 초기 번들에서 제외한다.
const SalesStats = lazy(() => import('./sales-stats').then((m) => ({ default: m.SalesStats })))

const STATS_DAYS = [7, 30, 90]
const DEFAULT_STATS_DAYS = 30

function kstDate(offsetDays = 0): string {
  return new Date(Date.now() + 9 * 3600 * 1000 + offsetDays * 86400 * 1000).toISOString().slice(0, 10)
}

export function PaymentsPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const query = readPaymentQuery(searchParams)
  // 통계 기간도 URL 에 두어 새로고침이나 공유한 주소에서 목록 기간과 어긋나지 않게 한다.
  const requestedDays = Number(searchParams.get('days'))
  const days = STATS_DAYS.includes(requestedDays) ? requestedDays : DEFAULT_STATS_DAYS

  const navigate = (next: PaymentQuery, nextDays: number) => {
    const params = toSearchParams(next)
    if (nextDays !== DEFAULT_STATS_DAYS) {
      params.set('days', String(nextDays))
    }
    setSearchParams(params)
  }
  // 조건이 바뀌면 첫 페이지부터 본다.
  const change = (patch: Partial<PaymentQuery>) => navigate({ ...query, ...patch, page: 1 }, days)
  const goToPage = (page: number) => navigate({ ...query, page }, days)
  // 위 통계와 같은 결제를 보도록 실결제와 최근 days 일로 함께 거른다.
  const statsScope = (statsDays: number) => ({ environment: 'PRODUCTION' as const, from: kstDate(1 - statsDays), to: kstDate() })
  const selectProduct = (productId: string) => change(productId ? { productId, ...statsScope(days) } : { productId })
  const changeDays = (next: number) => navigate(query.productId ? { ...query, ...statsScope(next), page: 1 } : query, next)

  return (
    <div className="space-y-8">
      <PageHeader
        title="결제 관리"
        description="매출과 판매 추이를 보고 스토어 결제를 찾습니다. 고객 문의는 주문 ID 나 거래 ID 로 결제를 찾습니다."
        actions={
          <Select value={String(days)} onChange={(e) => changeDays(Number(e.target.value))} className="w-28" aria-label="판매 현황 기간">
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
          <SalesStats days={days} selectedProduct={query.productId} onSelectProduct={selectProduct} />
        </Suspense>
      </section>

      <section className="space-y-4">
        <SectionTitle title="결제 내역" description="최신 구매순입니다. 행을 누르면 결제 상세와 전체 ID 를 봅니다." />
        <PaymentList query={query} onChange={change} onPage={goToPage} />
      </section>
    </div>
  )
}
