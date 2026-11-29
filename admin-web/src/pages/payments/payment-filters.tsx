import { useEffect, useState, type FormEvent } from 'react'
import { RotateCcw, Search, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Select } from '@/components/ui/select'
import { cn } from '@/lib/utils'
import { ENVIRONMENT_LABEL, PAYMENT_STATUSES, PLATFORM_LABEL, STATUS_META } from '@/types/payment'
import { EMPTY_FILTERS, hasFilter, type PaymentQuery } from './payment-query'

type ChangeQuery = (patch: Partial<PaymentQuery>) => void

const STATUS_TABS: { value: PaymentQuery['status']; label: string }[] = [
  { value: '', label: '전체' },
  ...PAYMENT_STATUSES.map((status) => ({ value: status, label: STATUS_META[status].label })),
]

/** 고르는 조건은 바로 반영하고, 입력하는 ID 는 Enter 로 반영한다(키마다 조회하지 않게). */
export function PaymentFilters({
  query,
  onChange,
  productName,
}: {
  query: PaymentQuery
  onChange: ChangeQuery
  /** 상품 조건의 이름. 목록에서 알아낸다. 결과가 없어 모르면 상품 ID 를 보여 준다. */
  productName?: string
}) {
  const [memberId, setMemberId] = useState(query.memberId)
  const [storeId, setStoreId] = useState(query.storeId)

  useEffect(() => setMemberId(query.memberId), [query.memberId])
  useEffect(() => setStoreId(query.storeId), [query.storeId])

  const submit = (e: FormEvent) => {
    e.preventDefault()
    onChange({ memberId: memberId.trim(), storeId: storeId.trim() })
  }

  // 제출하지 않은 입력은 조건에 없어서 조건만 비우면 입력란에 남는다.
  const reset = () => {
    setMemberId('')
    setStoreId('')
    onChange(EMPTY_FILTERS)
  }

  return (
    <div className="space-y-3 border-b p-3">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="inline-flex items-center rounded-md border bg-muted/40 p-0.5">
          {STATUS_TABS.map((tab) => (
            <button
              key={tab.value}
              type="button"
              onClick={() => onChange({ status: tab.value })}
              title={tab.value ? STATUS_META[tab.value].hint : undefined}
              className={cn(
                'rounded px-3 py-1 text-xs font-medium transition-colors',
                query.status === tab.value ? 'bg-background text-foreground shadow-sm' : 'text-muted-foreground hover:text-foreground',
              )}
            >
              {tab.label}
            </button>
          ))}
        </div>
        <div className="flex items-center gap-1.5">
          <Input
            type="date"
            className="h-8 w-[8.75rem] text-xs"
            value={query.from}
            max={query.to || undefined}
            onChange={(e) => onChange({ from: e.target.value })}
            aria-label="구매 시작일"
          />
          <span className="text-xs text-muted-foreground">~</span>
          <Input
            type="date"
            className="h-8 w-[8.75rem] text-xs"
            value={query.to}
            min={query.from || undefined}
            onChange={(e) => onChange({ to: e.target.value })}
            aria-label="구매 종료일"
          />
        </div>
      </div>

      <form className="flex flex-wrap items-center gap-2" onSubmit={submit}>
        <Select
          className="h-8 w-auto text-xs"
          value={query.platform}
          onChange={(e) => onChange({ platform: e.target.value as PaymentQuery['platform'] })}
          aria-label="스토어"
        >
          <option value="">스토어 전체</option>
          {Object.entries(PLATFORM_LABEL).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </Select>
        <Select
          className="h-8 w-auto text-xs"
          value={query.environment}
          onChange={(e) => onChange({ environment: e.target.value as PaymentQuery['environment'] })}
          aria-label="결제 환경"
        >
          <option value="">환경 전체</option>
          {Object.entries(ENVIRONMENT_LABEL).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </Select>
        <Input
          className="h-8 w-28 text-xs"
          inputMode="numeric"
          placeholder="회원 ID"
          value={memberId}
          onChange={(e) => setMemberId(e.target.value.replace(/\D/g, ''))}
          aria-label="회원 ID"
        />
        <div className="relative">
          <Search className="pointer-events-none absolute left-2.5 top-1/2 size-3.5 -translate-y-1/2 text-muted-foreground" />
          <Input
            className="h-8 w-72 pl-8 text-xs"
            placeholder="주문 ID 나 거래 ID 로 찾기 (Enter)"
            value={storeId}
            maxLength={128}
            onChange={(e) => setStoreId(e.target.value)}
            aria-label="주문 ID 나 거래 ID"
          />
        </div>
        {/* 입력이 둘이면 제출 버튼이 있어야 Enter 로 제출된다. */}
        <button type="submit" className="hidden" aria-hidden tabIndex={-1} />
        {query.productId && (
          <span className="inline-flex h-8 items-center gap-1 rounded-md border bg-muted/40 pl-2.5 pr-1 text-xs">
            <span className="text-muted-foreground">상품</span>
            <span className="font-medium">{productName ?? query.productId}</span>
            <button
              type="button"
              onClick={() => onChange({ productId: '' })}
              className="rounded p-0.5 text-muted-foreground hover:bg-muted hover:text-foreground"
              aria-label="상품 조건 해제"
            >
              <X className="size-3.5" />
            </button>
          </span>
        )}
        {hasFilter(query) && (
          <Button type="button" variant="ghost" size="sm" className="h-8 text-xs text-muted-foreground" onClick={reset}>
            <RotateCcw className="size-3.5" />
            초기화
          </Button>
        )}
      </form>
      {Boolean(query.from) !== Boolean(query.to) && (
        <p className="text-xs text-muted-foreground">구매 기간은 시작일과 종료일을 모두 고르면 적용됩니다.</p>
      )}
    </div>
  )
}
