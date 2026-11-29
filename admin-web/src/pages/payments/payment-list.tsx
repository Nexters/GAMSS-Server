import { useCustom } from '@refinedev/core'
import { useSearchParams } from 'react-router-dom'
import { ChevronLeft, ChevronRight } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import type { PaymentPage } from '@/types/payment'
import { PaymentFilters } from './payment-filters'
import { readPaymentQuery, toApiUrl, toSearchParams, type PaymentQuery } from './payment-query'
import { PaymentTable } from './payment-table'
import { SectionError } from '../dashboard/chart-shared'

const PAGE_SIZE = 20

export function PaymentList() {
  const [searchParams, setSearchParams] = useSearchParams()
  const query = readPaymentQuery(searchParams)
  const url = toApiUrl(query, PAGE_SIZE)

  const { data, isLoading, isError, refetch } = useCustom<PaymentPage>({
    url,
    method: 'get',
    queryOptions: { queryKey: ['admin-payments', url] },
  })

  // 조건이 바뀌면 첫 페이지부터 본다.
  const change = (patch: Partial<PaymentQuery>) => setSearchParams(toSearchParams({ ...query, ...patch, page: 1 }))
  const goTo = (page: number) => setSearchParams(toSearchParams({ ...query, page }))

  const page = data?.data
  const total = page?.totalElements ?? 0
  const lastPage = Math.max(1, page?.totalPages ?? 1)

  return (
    <Card className="overflow-hidden">
      <PaymentFilters query={query} onChange={change} />

      {isError && !page ? (
        <div className="p-3">
          <SectionError onRetry={() => refetch()} />
        </div>
      ) : (
        <PaymentTable
          payments={page?.content ?? []}
          isLoading={isLoading}
          skeletonRows={8}
          emptyHint={
            query.memberId
              ? '이 회원의 결제가 없거나, 탈퇴해 회원 연결이 끊겼습니다. 탈퇴한 회원의 결제는 거래 ID 나 주문 ID 로 찾으세요.'
              : '조건에 맞는 결제가 없습니다.'
          }
        />
      )}

      <div className="flex items-center justify-between border-t px-4 py-3">
        <p className="text-xs text-muted-foreground">총 {total.toLocaleString()}건</p>
        <div className="flex items-center gap-2">
          <Button variant="outline" size="sm" disabled={query.page <= 1 || isLoading} onClick={() => goTo(query.page - 1)}>
            <ChevronLeft className="size-4" />
            이전
          </Button>
          <span className="min-w-16 text-center text-xs tabular-nums text-muted-foreground">
            {query.page} / {lastPage}
          </span>
          <Button
            variant="outline"
            size="sm"
            disabled={query.page >= lastPage || isLoading}
            onClick={() => goTo(query.page + 1)}
          >
            다음
            <ChevronRight className="size-4" />
          </Button>
        </div>
      </div>
    </Card>
  )
}
