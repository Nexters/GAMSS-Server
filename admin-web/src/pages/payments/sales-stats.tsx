import { useState } from 'react'
import { useCustom } from '@refinedev/core'
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { Card } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import { MetricCard } from '@/components/metric-card'
import { SegmentedTabs } from '@/components/segmented-tabs'
import type { PaymentSalesStats } from '@/types/payment'
import { SectionError, SeriesTooltip, shortDate } from '../dashboard/chart-shared'

type Days = '7' | '30' | '90'

const DAY_OPTIONS: { value: Days; label: string }[] = [
  { value: '7', label: '7일' },
  { value: '30', label: '30일' },
  { value: '90', label: '90일' },
]

const COUNT_COLOR = '#18181b'
const QUANTITY_COLOR = '#10b981'

export function SalesStats() {
  const [days, setDays] = useState<Days>('30')
  const { data, isLoading, isError, refetch } = useCustom<PaymentSalesStats>({
    url: `/api/admin/payments/stats?days=${days}`,
    method: 'get',
    queryOptions: { queryKey: ['admin-payment-stats', days] },
  })

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <p className="text-xs text-muted-foreground">
          실결제만 집계합니다(Sandbox 제외). 회수 토큰은 구매한 날에 셉니다. 원화 매출은 스토어 보고서를 보세요.
        </p>
        <SegmentedTabs value={days} onChange={setDays} options={DAY_OPTIONS} />
      </div>
      <StatsBody stats={data?.data} isLoading={isLoading} isError={isError} onRetry={() => refetch()} />
    </div>
  )
}

function StatsBody({
  stats,
  isLoading,
  isError,
  onRetry,
}: {
  stats?: PaymentSalesStats
  isLoading: boolean
  isError: boolean
  onRetry: () => void
}) {
  if (isError && !stats) {
    return <SectionError onRetry={onRetry} />
  }
  if (isLoading || !stats) {
    return (
      <div className="space-y-4">
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-[92px]" />
          ))}
        </div>
        <Skeleton className="h-[268px]" />
      </div>
    )
  }

  const trend = stats.daily.map((d) => ({
    label: shortDate(d.date),
    paymentCount: d.tally.paymentCount,
    quantity: d.tally.quantity,
  }))

  return (
    <div className="space-y-4">
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <MetricCard label="결제 건수" value={stats.total.paymentCount.toLocaleString()} />
        <MetricCard label="판매 수량" value={stats.total.quantity.toLocaleString()} />
        <MetricCard label="지급 토큰" value={stats.total.grantedTokens.toLocaleString()} />
        <MetricCard
          label="회수 토큰"
          value={stats.total.refundedTokens.toLocaleString()}
          tone={stats.total.refundedTokens > 0 ? 'danger' : 'default'}
        />
      </div>

      <div className="grid gap-4 lg:grid-cols-3">
        <Card className="p-5 lg:col-span-2">
          <p className="text-sm font-medium">일별 판매</p>
          <div className="mt-2 h-[200px]">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={trend} margin={{ top: 8, right: 8, bottom: 0, left: -18 }}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="hsl(var(--border))" />
                <XAxis dataKey="label" tickLine={false} axisLine={false} tick={{ fontSize: 11, fill: '#a1a1aa' }} minTickGap={16} />
                <YAxis allowDecimals={false} tickLine={false} axisLine={false} width={28} tick={{ fontSize: 11, fill: '#a1a1aa' }} />
                <Tooltip content={<SeriesTooltip />} cursor={{ fill: 'hsl(var(--muted))' }} />
                <Bar dataKey="paymentCount" name="결제" fill={COUNT_COLOR} radius={[2, 2, 0, 0]} />
                <Bar dataKey="quantity" name="수량" fill={QUANTITY_COLOR} radius={[2, 2, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
          <div className="mt-2 flex items-center justify-center gap-4 text-xs text-muted-foreground">
            <span className="flex items-center gap-1.5">
              <span className="size-2 rounded-full" style={{ background: COUNT_COLOR }} />
              결제 건수
            </span>
            <span className="flex items-center gap-1.5">
              <span className="size-2 rounded-full" style={{ background: QUANTITY_COLOR }} />
              판매 수량
            </span>
          </div>
        </Card>

        <Card className="p-5">
          <p className="text-sm font-medium">상품별 판매</p>
          {stats.products.length === 0 ? (
            <div className="flex h-[200px] items-center justify-center text-sm text-muted-foreground">데이터 없음</div>
          ) : (
            <table className="mt-3 w-full text-sm">
              <thead>
                <tr className="text-xs text-muted-foreground">
                  <th className="pb-2 text-left font-normal">상품</th>
                  <th className="pb-2 text-right font-normal">수량</th>
                  <th className="pb-2 text-right font-normal">회수</th>
                </tr>
              </thead>
              <tbody className="divide-y">
                {stats.products.map((p) => (
                  <tr key={p.productId}>
                    <td className="py-2 font-mono text-xs">{p.productId}</td>
                    <td className="py-2 text-right tabular-nums">{p.tally.quantity.toLocaleString()}</td>
                    <td className="py-2 text-right tabular-nums text-muted-foreground">
                      {p.tally.refundedTokens.toLocaleString()}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </Card>
      </div>
    </div>
  )
}
