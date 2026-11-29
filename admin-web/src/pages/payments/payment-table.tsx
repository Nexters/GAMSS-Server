import { Link } from 'react-router-dom'
import { CreditCard } from 'lucide-react'
import { Skeleton } from '@/components/ui/skeleton'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { formatDateTime } from '@/lib/format'
import { ENVIRONMENT_LABEL, PLATFORM_LABEL, type Payment } from '@/types/payment'
import { PaymentStatusBadge } from './payment-status-badge'

const COLUMNS = 8

export function PaymentTable({
  payments,
  isLoading,
  skeletonRows,
  emptyHint,
}: {
  payments: Payment[]
  isLoading: boolean
  skeletonRows: number
  emptyHint: string
}) {
  return (
    <Table>
      <TableHeader>
        <TableRow className="hover:bg-transparent">
          <TableHead className="w-40">구매일</TableHead>
          <TableHead className="w-28">스토어</TableHead>
          <TableHead>상품</TableHead>
          <TableHead className="w-28 text-right">지급 / 회수</TableHead>
          <TableHead className="w-28">상태</TableHead>
          <TableHead>주문 / 거래 ID</TableHead>
          <TableHead className="w-20">회원</TableHead>
          <TableHead className="w-16">ID</TableHead>
        </TableRow>
      </TableHeader>
      <TableBody>
        {isLoading ? (
          Array.from({ length: skeletonRows }).map((_, i) => (
            <TableRow key={i} className="hover:bg-transparent">
              {Array.from({ length: COLUMNS }).map((__, j) => (
                <TableCell key={j}>
                  <Skeleton className="h-4 w-full max-w-24" />
                </TableCell>
              ))}
            </TableRow>
          ))
        ) : payments.length === 0 ? (
          <TableRow className="hover:bg-transparent">
            <TableCell colSpan={COLUMNS} className="py-16">
              <div className="flex flex-col items-center gap-2 text-center">
                <div className="flex size-10 items-center justify-center rounded-full bg-muted">
                  <CreditCard className="size-5 text-muted-foreground" />
                </div>
                <p className="text-sm font-medium">결제가 없습니다</p>
                <p className="max-w-md text-xs text-muted-foreground">{emptyHint}</p>
              </div>
            </TableCell>
          </TableRow>
        ) : (
          payments.map((payment) => <PaymentRow key={payment.id} payment={payment} />)
        )}
      </TableBody>
    </Table>
  )
}

function PaymentRow({ payment }: { payment: Payment }) {
  return (
    <TableRow>
      <TableCell className="text-sm text-muted-foreground">{formatDateTime(payment.purchasedAt)}</TableCell>
      <TableCell className="text-sm">
        <div>{PLATFORM_LABEL[payment.platform]}</div>
        {payment.environment === 'SANDBOX' && (
          <div className="text-xs text-amber-600">{ENVIRONMENT_LABEL.SANDBOX}</div>
        )}
      </TableCell>
      <TableCell className="text-sm">
        <span className="font-mono text-xs">{payment.productId}</span>
        {payment.quantity > 1 && <span className="ml-1 text-muted-foreground">x{payment.quantity}</span>}
      </TableCell>
      <TableCell className="text-right text-sm tabular-nums">
        <div>{payment.grantedTokens.toLocaleString()}</div>
        {payment.refundedTokens > 0 && (
          <div className="text-xs text-red-600">-{payment.refundedTokens.toLocaleString()}</div>
        )}
      </TableCell>
      <TableCell>
        <PaymentStatusBadge status={payment.status} />
      </TableCell>
      <TableCell className="max-w-[16rem]">
        <p className="truncate font-mono text-xs" title={payment.storeOrderId ?? payment.storeTransactionKey}>
          {payment.storeOrderId ?? payment.storeTransactionKey}
        </p>
      </TableCell>
      <TableCell className="text-sm">
        {payment.memberId === null ? (
          <span className="text-xs text-muted-foreground">연결 없음</span>
        ) : (
          <Link className="font-mono text-xs underline-offset-2 hover:underline" to={`/members/${payment.memberId}`}>
            {payment.memberId}
          </Link>
        )}
      </TableCell>
      <TableCell className="font-mono text-xs text-muted-foreground">{payment.id}</TableCell>
    </TableRow>
  )
}
