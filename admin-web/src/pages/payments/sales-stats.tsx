import { useCustom } from '@refinedev/core'
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { Banknote, Coins, ReceiptText, Undo2 } from 'lucide-react'
import { MetricCard } from '@/components/metric-card'
import { Card } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import { cn } from '@/lib/utils'
import { formatTokens, formatWon, productLabel, type PaymentSalesStats, type SalesTally } from '@/types/payment'
import { SectionError, shortDate } from '../dashboard/chart-shared'

const TREND_COLOR = '#18181b'
const SHARE_COLOR = '#10b981'

interface TrendPoint {
  label: string
  netSales: number
  tally: SalesTally
}

/** 축 눈금용. 12,000 → "1.2만" */
function compactWon(amount: number): string {
  return amount >= 10_000 ? `${(Math.round(amount / 1_000) / 10).toLocaleString()}만` : amount.toLocaleString()
}

function TrendTooltip(props: { active?: boolean; payload?: { payload?: TrendPoint }[]; label?: string }) {
  const point = props.payload?.[0]?.payload
  if (!props.active || !point) {
    return null
  }
  const { tally } = point
  return (
    <div className="space-y-0.5 rounded-md border bg-background px-2.5 py-1.5 text-xs shadow-sm">
      <p className="mb-1 font-medium">{props.label}</p>
      <p>
        순매출 <span className="font-medium tabular-nums">{formatWon(tally.netSalesAmountKrw)}</span>
      </p>
      <p className="text-muted-foreground">
        결제 <span className="tabular-nums">{tally.paymentCount.toLocaleString()}건</span>, 수량{' '}
        <span className="tabular-nums">{tally.quantity.toLocaleString()}개</span>
      </p>
      {tally.refundedAmountKrw > 0 && <p className="text-rose-600">환불 -{formatWon(tally.refundedAmountKrw)}</p>}
    </div>
  )
}

function refundRate(tally: SalesTally): string {
  if (tally.grantedTokens === 0) {
    return '지급 대비 -'
  }
  return `지급 대비 ${((tally.refundedTokens / tally.grantedTokens) * 100).toFixed(1)}%`
}

export function SalesStats({
  days,
  selectedProduct,
  onSelectProduct,
}: {
  days: number
  selectedProduct: string
  onSelectProduct: (productId: string) => void
}) {
  const { data, isLoading, isError, refetch } = useCustom<PaymentSalesStats>({
    url: `/api/admin/payments/stats?days=${days}`,
    method: 'get',
    queryOptions: { queryKey: ['admin-payment-stats', days] },
  })
  const stats = data?.data

  if (isError && !stats) {
    return <SectionError onRetry={() => refetch()} />
  }

  if (isLoading || !stats) {
    return (
      <div className="space-y-4">
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-[92px]" />
          ))}
        </div>
        <div className="grid gap-4 lg:grid-cols-[minmax(0,3fr)_minmax(0,2fr)]">
          <Skeleton className="h-[276px]" />
          <Skeleton className="h-[276px]" />
        </div>
      </div>
    )
  }

  const { total, products } = stats
  const trend: TrendPoint[] = stats.daily.map((d) => ({ label: shortDate(d.date), netSales: d.tally.netSalesAmountKrw, tally: d.tally }))
  const maxSales = Math.max(1, ...products.map((p) => p.tally.netSalesAmountKrw))

  return (
    <div className="space-y-4">
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <MetricCard
          label="순매출"
          value={formatWon(total.netSalesAmountKrw)}
          hint={
            <>
              판매 {formatWon(total.salesAmountKrw)}
              {total.refundedAmountKrw > 0 && <span className="text-rose-600">, 환불 -{formatWon(total.refundedAmountKrw)}</span>}
            </>
          }
          icon={<Banknote className="size-4" />}
        />
        <MetricCard
          label="결제"
          value={`${total.paymentCount.toLocaleString()}건`}
          hint={`판매 수량 ${total.quantity.toLocaleString()}개`}
          icon={<ReceiptText className="size-4" />}
        />
        <MetricCard
          label="지급 토큰"
          value={formatTokens(total.grantedTokens)}
          hint={`${total.grantedTokens.toLocaleString()} 토큰`}
          icon={<Coins className="size-4" />}
        />
        <MetricCard
          label="환불 회수 토큰"
          value={formatTokens(total.refundedTokens)}
          hint={refundRate(total)}
          tone={total.refundedTokens > 0 ? 'danger' : 'default'}
          icon={<Undo2 className="size-4" />}
        />
      </div>

      <div className="grid gap-4 lg:grid-cols-[minmax(0,3fr)_minmax(0,2fr)]">
        <Card className="p-5">
          <div className="flex items-baseline justify-between">
            <p className="text-sm font-medium">일별 순매출</p>
            <p className="text-xs text-muted-foreground">최근 {trend.length}일</p>
          </div>
          <div className="mt-2 h-[200px]">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={trend} margin={{ top: 8, right: 8, bottom: 0, left: 0 }}>
                <defs>
                  <linearGradient id="salesFill" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stopColor={TREND_COLOR} stopOpacity={0.12} />
                    <stop offset="100%" stopColor={TREND_COLOR} stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="hsl(var(--border))" />
                <XAxis dataKey="label" tickLine={false} axisLine={false} tick={{ fontSize: 11, fill: '#a1a1aa' }} minTickGap={16} />
                <YAxis
                  allowDecimals={false}
                  tickLine={false}
                  axisLine={false}
                  width={40}
                  tick={{ fontSize: 11, fill: '#a1a1aa' }}
                  tickFormatter={compactWon}
                />
                <Tooltip content={<TrendTooltip />} cursor={{ stroke: 'hsl(var(--border))' }} />
                <Area
                  type="linear"
                  dataKey="netSales"
                  name="순매출"
                  stroke={TREND_COLOR}
                  strokeWidth={2}
                  fill="url(#salesFill)"
                  isAnimationActive={false}
                  dot={false}
                  activeDot={{ r: 4 }}
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
          <p className="mt-2 text-center text-xs text-muted-foreground">그래프에 올리면 그날의 결제 건수와 환불을 봅니다</p>
        </Card>

        <Card className="p-5">
          <div className="flex items-baseline justify-between gap-3">
            <p className="text-sm font-medium">상품별 순매출</p>
            <p className="text-xs text-muted-foreground">
              {selectedProduct ? '다시 누르면 필터를 해제합니다' : '누르면 아래 목록이 걸러집니다'}
            </p>
          </div>
          {products.length === 0 ? (
            <div className="flex h-[200px] items-center justify-center text-sm text-muted-foreground">이 기간에 판매가 없습니다</div>
          ) : (
            <div className="mt-4 space-y-1">
              {products.map((p) => {
                const active = selectedProduct === p.productId
                const dimmed = selectedProduct !== '' && !active
                const share = total.netSalesAmountKrw > 0 ? Math.round((p.tally.netSalesAmountKrw / total.netSalesAmountKrw) * 100) : 0
                return (
                  <button
                    key={p.productId}
                    type="button"
                    onClick={() => onSelectProduct(active ? '' : p.productId)}
                    className={cn(
                      'grid w-full grid-cols-[9.5rem_1fr_6rem] items-center gap-3 rounded-md px-2 py-2 text-left text-sm transition-colors hover:bg-muted/60',
                      active && 'bg-muted',
                      dimmed && 'opacity-50',
                    )}
                  >
                    <span className="min-w-0" title={p.productId}>
                      <span className="block truncate font-medium">{productLabel(p.unitTokens)}</span>
                      <span className="block whitespace-nowrap text-[11px] text-muted-foreground">
                        {p.tally.quantity.toLocaleString()}개 판매
                        {p.tally.refundedAmountKrw > 0 && <span className="text-rose-600">, 환불 -{formatWon(p.tally.refundedAmountKrw)}</span>}
                      </span>
                    </span>
                    <span className="h-1.5 overflow-hidden rounded-full bg-muted">
                      <span
                        className="block h-full rounded-full"
                        style={{ width: `${(p.tally.netSalesAmountKrw / maxSales) * 100}%`, background: SHARE_COLOR }}
                      />
                    </span>
                    <span className="text-right tabular-nums">
                      {formatWon(p.tally.netSalesAmountKrw)}
                      <span className="block text-[11px] text-muted-foreground">{share}%</span>
                    </span>
                  </button>
                )
              })}
            </div>
          )}
        </Card>
      </div>
    </div>
  )
}
