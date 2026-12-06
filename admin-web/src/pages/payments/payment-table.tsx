import { Link } from 'react-router-dom'
import { CreditCard } from 'lucide-react'
import { Skeleton } from '@/components/ui/skeleton'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { cn } from '@/lib/utils'
import { PLATFORM_LABEL, formatWon, productLabel, type Payment } from '@/types/payment'
import { PaymentStatusBadge } from './payment-status-badge'
import { shortDateTime, storeIdOf } from './payment-format'
import { SandboxTag } from './sandbox-tag'

const COLUMN_COUNT = 8

export function PaymentTable({
  payments,
  isLoading,
  skeletonRows,
  emptyHint,
  selectedId,
  onSelect,
}: {
  payments: Payment[]
  isLoading: boolean
  skeletonRows: number
  emptyHint: string
  selectedId: number | null
  onSelect: (payment: Payment) => void
}) {
  return (
    <div className="overflow-x-auto">
      <Table>
        <TableHeader>
          <TableRow className="hover:bg-transparent">
            <TableHead className="w-32">구매 시각</TableHead>
            <TableHead className="w-40">상품</TableHead>
            <TableHead className="w-32">스토어</TableHead>
            <TableHead className="w-28 text-right">판매액</TableHead>
            <TableHead className="w-28 text-right">지급 토큰</TableHead>
            <TableHead className="w-32">상태</TableHead>
            <TableHead className="min-w-[14rem]">주문 / 거래 ID</TableHead>
            <TableHead className="w-24">회원</TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {isLoading ? (
            Array.from({ length: skeletonRows }).map((_, i) => (
              <TableRow key={i} className="hover:bg-transparent">
                {Array.from({ length: COLUMN_COUNT }).map((__, j) => (
                  <TableCell key={j}>
                    <Skeleton className={cn('h-4', j === 6 ? 'w-40' : 'w-16')} />
                  </TableCell>
                ))}
              </TableRow>
            ))
          ) : payments.length === 0 ? (
            <TableRow className="hover:bg-transparent">
              <TableCell colSpan={COLUMN_COUNT} className="py-16">
                <div className="flex flex-col items-center gap-2 text-center">
                  <div className="flex size-10 items-center justify-center rounded-full bg-muted">
                    <CreditCard className="size-5 text-muted-foreground" />
                  </div>
                  <p className="text-sm font-medium">조건에 맞는 결제가 없습니다</p>
                  <p className="max-w-md text-xs text-muted-foreground">{emptyHint}</p>
                </div>
              </TableCell>
            </TableRow>
          ) : (
            payments.map((payment) => (
              <TableRow
                key={payment.id}
                onClick={() => onSelect(payment)}
                className={cn('cursor-pointer', selectedId === payment.id && 'bg-muted hover:bg-muted')}
              >
                <TableCell className="whitespace-nowrap text-sm tabular-nums text-muted-foreground">
                  {shortDateTime(payment.purchasedAt)}
                </TableCell>
                <TableCell>
                  <p className="whitespace-nowrap font-medium">
                    {productLabel(payment.unitTokens)}
                    {payment.quantity > 1 && <span className="ml-1 font-normal text-muted-foreground">x{payment.quantity}</span>}
                  </p>
                </TableCell>
                <TableCell className="whitespace-nowrap text-sm">
                  {PLATFORM_LABEL[payment.platform]}
                  {payment.environment === 'SANDBOX' && <SandboxTag className="ml-1.5" />}
                </TableCell>
                <TableCell className="whitespace-nowrap text-right tabular-nums">
                  {formatWon(payment.listAmountKrw)}
                  {payment.refundedAmountKrw > 0 && (
                    <p className="text-xs text-rose-600">-{formatWon(payment.refundedAmountKrw)}</p>
                  )}
                </TableCell>
                <TableCell className="whitespace-nowrap text-right tabular-nums">
                  {payment.grantedTokens.toLocaleString()}
                  {payment.refundedTokens > 0 && (
                    <p className="text-xs text-rose-600">-{payment.refundedTokens.toLocaleString()}</p>
                  )}
                </TableCell>
                <TableCell>
                  <PaymentStatusBadge status={payment.status} />
                </TableCell>
                <TableCell className="max-w-0">
                  <p className="truncate font-mono text-xs text-muted-foreground">{storeIdOf(payment)}</p>
                </TableCell>
                <TableCell className="text-sm">
                  {payment.memberId === null ? (
                    <span className="text-xs text-muted-foreground">탈퇴</span>
                  ) : (
                    <Link
                      to={`/members/${payment.memberId}`}
                      onClick={(e) => e.stopPropagation()}
                      className="font-mono text-xs text-foreground underline-offset-4 hover:underline"
                    >
                      #{payment.memberId}
                    </Link>
                  )}
                </TableCell>
              </TableRow>
            ))
          )}
        </TableBody>
      </Table>
    </div>
  )
}
