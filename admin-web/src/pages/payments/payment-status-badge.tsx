import { Badge } from '@/components/ui/badge'
import { STATUS_LABEL, type PaymentStatus } from '@/types/payment'

const VARIANT: Record<PaymentStatus, 'success' | 'destructive' | 'secondary' | 'muted'> = {
  NORMAL: 'success',
  PARTIALLY_REFUNDED: 'secondary',
  REFUNDED: 'destructive',
  CONSUME_PENDING: 'muted',
}

export function PaymentStatusBadge({ status }: { status: PaymentStatus }) {
  return <Badge variant={VARIANT[status]}>{STATUS_LABEL[status]}</Badge>
}
