import { useState } from 'react'
import { useCustom } from '@refinedev/core'
import { ChevronLeft, ChevronRight, RotateCcw } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { ApiError } from '@/lib/api'
import { productLabel, type Payment, type PaymentPage } from '@/types/payment'
import { PaymentDetailPanel } from './payment-detail-panel'
import { PaymentFilters } from './payment-filters'
import { toApiUrl, type PaymentQuery } from './payment-query'
import { PaymentTable } from './payment-table'

const PAGE_SIZE = 20

export function PaymentList({
  query,
  onChange,
  onPage,
}: {
  query: PaymentQuery
  onChange: (patch: Partial<PaymentQuery>) => void
  onPage: (page: number) => void
}) {
  const [selected, setSelected] = useState<Payment | null>(null)
  const url = toApiUrl(query, PAGE_SIZE)
  const { data, isLoading, isError, error, refetch } = useCustom<PaymentPage>({
    url,
    method: 'get',
    queryOptions: { queryKey: ['admin-payments', url] },
  })

  const page = data?.data
  const total = page?.totalElements ?? 0
  const lastPage = Math.max(1, page?.totalPages ?? 1)
  const rangeStart = total === 0 ? 0 : (query.page - 1) * PAGE_SIZE + 1
  const rangeEnd = Math.min(query.page * PAGE_SIZE, total)

  return (
    <>
      <Card className="overflow-hidden">
        <PaymentFilters
          query={query}
          onChange={onChange}
          productName={query.productId && page?.content[0] ? productLabel(page.content[0].unitTokens) : undefined}
        />

        {isError && !page ? (
          // 없는 회원 ID 처럼 조건이 틀린 경우도 있어 서버가 알려 준 이유를 그대로 보여 준다.
          <div className="flex flex-col items-center gap-3 py-16 text-center">
            <p className="text-sm text-muted-foreground">
              {error instanceof ApiError && error.detail ? error.detail : '결제 내역을 불러오지 못했습니다.'}
            </p>
            <Button variant="outline" size="sm" onClick={() => refetch()}>
              <RotateCcw className="size-4" />
              다시 시도
            </Button>
          </div>
        ) : (
          <PaymentTable
            payments={page?.content ?? []}
            isLoading={isLoading}
            skeletonRows={8}
            selectedId={selected?.id ?? null}
            onSelect={setSelected}
            emptyHint={
              query.memberId
                ? '이 회원의 결제가 없습니다. 탈퇴한 회원은 연결이 끊겨 회원 ID 로 찾을 수 없으니 주문 ID 나 거래 ID 로 찾으세요.'
                : '기간을 넓히거나 조건을 바꿔 보세요.'
            }
          />
        )}

        <div className="flex items-center justify-between border-t px-4 py-3">
          <p className="text-xs text-muted-foreground">
            {total === 0 ? '0건' : `${rangeStart}–${rangeEnd} / ${total.toLocaleString()}건`}
          </p>
          <div className="flex items-center gap-2">
            <Button variant="outline" size="sm" disabled={query.page <= 1 || isLoading} onClick={() => onPage(query.page - 1)}>
              <ChevronLeft className="size-4" />
              이전
            </Button>
            <span className="min-w-16 text-center text-xs tabular-nums text-muted-foreground">
              {query.page} / {lastPage}
            </span>
            <Button variant="outline" size="sm" disabled={query.page >= lastPage || isLoading} onClick={() => onPage(query.page + 1)}>
              다음
              <ChevronRight className="size-4" />
            </Button>
          </div>
        </div>
      </Card>

      {selected && <PaymentDetailPanel key={selected.id} payment={selected} onClose={() => setSelected(null)} />}
    </>
  )
}
