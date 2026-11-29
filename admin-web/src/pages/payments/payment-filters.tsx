import { useEffect, useState, type FormEvent } from 'react'
import { Search, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Select } from '@/components/ui/select'
import { ENVIRONMENT_LABEL, PLATFORM_LABEL, STATUS_LABEL } from '@/types/payment'
import type { PaymentQuery } from './payment-query'

type ChangeQuery = (patch: Partial<PaymentQuery>) => void

/** 고르는 조건은 바로 반영하고, 입력하는 ID 는 Enter 나 검색 버튼으로 반영한다(키마다 조회하지 않게). */
export function PaymentFilters({ query, onChange }: { query: PaymentQuery; onChange: ChangeQuery }) {
  const [memberId, setMemberId] = useState(query.memberId)
  const [storeId, setStoreId] = useState(query.storeId)

  useEffect(() => setMemberId(query.memberId), [query.memberId])
  useEffect(() => setStoreId(query.storeId), [query.storeId])

  const submit = (e: FormEvent) => {
    e.preventDefault()
    onChange({ memberId: memberId.replace(/\D/g, ''), storeId: storeId.trim() })
  }

  const hasFilter = Boolean(
    query.from || query.to || query.platform || query.status || query.environment || query.memberId || query.storeId,
  )

  return (
    <div className="space-y-3 border-b p-3">
      <div className="flex flex-wrap items-center gap-2">
        <Input
          type="date"
          className="w-40"
          aria-label="시작일"
          value={query.from}
          max={query.to || undefined}
          onChange={(e) => onChange({ from: e.target.value })}
        />
        <span className="text-xs text-muted-foreground">~</span>
        <Input
          type="date"
          className="w-40"
          aria-label="종료일"
          value={query.to}
          min={query.from || undefined}
          onChange={(e) => onChange({ to: e.target.value })}
        />
        <Select
          className="w-36"
          aria-label="스토어"
          value={query.platform}
          onChange={(e) => onChange({ platform: e.target.value as PaymentQuery['platform'] })}
        >
          <option value="">모든 스토어</option>
          {Object.entries(PLATFORM_LABEL).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </Select>
        <Select
          className="w-36"
          aria-label="상태"
          value={query.status}
          onChange={(e) => onChange({ status: e.target.value as PaymentQuery['status'] })}
        >
          <option value="">모든 상태</option>
          {Object.entries(STATUS_LABEL).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </Select>
        <Select
          className="w-32"
          aria-label="환경"
          value={query.environment}
          onChange={(e) => onChange({ environment: e.target.value as PaymentQuery['environment'] })}
        >
          <option value="">모든 환경</option>
          {Object.entries(ENVIRONMENT_LABEL).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </Select>
      </div>

      <form className="flex flex-wrap items-center gap-2" onSubmit={submit}>
        <Input
          className="w-32"
          inputMode="numeric"
          placeholder="회원 ID"
          value={memberId}
          onChange={(e) => setMemberId(e.target.value)}
        />
        <Input
          className="w-80"
          placeholder="Apple 거래 ID 또는 Google 주문 ID"
          value={storeId}
          maxLength={128}
          onChange={(e) => setStoreId(e.target.value)}
        />
        <Button type="submit" variant="outline" size="sm">
          <Search className="size-4" />
          검색
        </Button>
        {hasFilter && (
          <Button
            type="button"
            variant="ghost"
            size="sm"
            onClick={() =>
              onChange({ from: '', to: '', platform: '', status: '', environment: '', memberId: '', storeId: '' })
            }
          >
            <X className="size-4" />
            조건 지우기
          </Button>
        )}
        {Boolean(query.from) !== Boolean(query.to) && (
          <span className="text-xs text-muted-foreground">기간은 시작일과 종료일을 모두 고르면 적용됩니다.</span>
        )}
      </form>
    </div>
  )
}
