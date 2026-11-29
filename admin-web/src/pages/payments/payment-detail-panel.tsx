import { useEffect, useState, type ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { Check, Copy, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { formatDateTime } from '@/lib/format'
import { ENVIRONMENT_LABEL, PLATFORM_LABEL, STATUS_META, formatWon, productLabel, type Payment } from '@/types/payment'
import { PaymentStatusBadge } from './payment-status-badge'
import { SandboxTag } from './sandbox-tag'

/** 오른쪽에서 열리는 결제 상세. 목록에서 잘리는 ID 를 전부 보여 주고 복사할 수 있게 한다(고객 문의 대응). */
export function PaymentDetailPanel({ payment, onClose }: { payment: Payment; onClose: () => void }) {
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => e.key === 'Escape' && onClose()
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [onClose])

  const remaining = payment.grantedTokens - payment.refundedTokens

  return (
    <aside className="fixed inset-y-0 right-0 z-40 flex w-full max-w-[480px] flex-col border-l bg-background shadow-[-24px_0_48px_-24px_rgba(0,0,0,0.25)] animate-in slide-in-from-right duration-200">
      <div className="flex items-start justify-between gap-3 border-b px-5 py-4">
        <div className="min-w-0 space-y-1.5">
          <p className="truncate text-base font-semibold tracking-tight">
            {productLabel(payment.unitTokens)}
            {payment.quantity > 1 && <span className="ml-1 font-normal text-muted-foreground">x{payment.quantity}</span>}
          </p>
          <div className="flex items-center gap-1.5">
            <PaymentStatusBadge status={payment.status} />
            {payment.environment === 'SANDBOX' && <SandboxTag />}
          </div>
        </div>
        <Button variant="ghost" size="sm" onClick={onClose} aria-label="닫기">
          <X className="size-4" />
        </Button>
      </div>

      <div className="flex-1 space-y-5 overflow-y-auto px-5 py-5">
        <p className="rounded-md bg-muted/50 px-3 py-2 text-xs text-muted-foreground">{STATUS_META[payment.status].hint}</p>

        <div className="grid grid-cols-3 divide-x rounded-lg border">
          <TokenFigure label="지급" value={payment.grantedTokens} />
          <TokenFigure label="회수" value={payment.refundedTokens} tone={payment.refundedTokens > 0 ? 'danger' : 'default'} />
          <TokenFigure label="남음" value={remaining} />
        </div>

        <dl className="divide-y rounded-lg border">
          <Field label="구매 시각">{formatDateTime(payment.purchasedAt)}</Field>
          <Field label="스토어">
            {PLATFORM_LABEL[payment.platform]}
            <span className="ml-1.5 text-muted-foreground">{ENVIRONMENT_LABEL[payment.environment]}</span>
          </Field>
          <Field label="상품 ID">
            <span className="font-mono text-xs">{payment.productId}</span>
          </Field>
          <Field label="판매액">
            {formatWon(payment.listAmountKrw)}
            {payment.refundedAmountKrw > 0 && <span className="ml-1.5 text-rose-600">환불 -{formatWon(payment.refundedAmountKrw)}</span>}
            <p className="mt-1 text-[11px] text-muted-foreground">결제 당시 정가 x 수량입니다. 스토어 수수료와 할인은 빼지 않았습니다.</p>
          </Field>
          {payment.storeOrderId && (
            <Field label="주문 ID">
              <CopyableId value={payment.storeOrderId} />
            </Field>
          )}
          <Field label={payment.platform === 'APPLE' ? '거래 ID' : '거래 키'}>
            <CopyableId value={payment.storeTransactionKey} />
            {payment.platform === 'GOOGLE' && (
              <p className="mt-1 text-[11px] text-muted-foreground">purchaseToken 의 해시입니다. 고객 문의는 주문 ID 로 찾습니다.</p>
            )}
          </Field>
          {payment.platform === 'GOOGLE' && (
            <Field label="소진 처리">
              {payment.consumedAt ? formatDateTime(payment.consumedAt) : <span className="text-muted-foreground">아직</span>}
            </Field>
          )}
          <Field label="회원">
            {payment.memberId === null ? (
              <span className="text-muted-foreground">탈퇴해 연결된 회원이 없습니다</span>
            ) : (
              <Link to={`/members/${payment.memberId}`} className="font-medium underline-offset-4 hover:underline">
                회원 #{payment.memberId} 상세 보기
              </Link>
            )}
          </Field>
        </dl>
      </div>

      <p className="flex justify-between border-t px-5 py-2.5 text-[11px] text-muted-foreground">
        <span className="tabular-nums">결제 #{payment.id}</span>
        <span>Esc 로 닫기</span>
      </p>
    </aside>
  )
}

function TokenFigure({ label, value, tone = 'default' }: { label: string; value: number; tone?: 'default' | 'danger' }) {
  return (
    <div className="px-3 py-2.5">
      <p className="text-xs text-muted-foreground">{label}</p>
      <p className={tone === 'danger' ? 'mt-0.5 font-semibold tabular-nums text-rose-600' : 'mt-0.5 font-semibold tabular-nums'}>
        {value.toLocaleString()}
      </p>
    </div>
  )
}

function Field({ label, children }: { label: string; children: ReactNode }) {
  return (
    <div className="grid grid-cols-[6rem_1fr] gap-3 px-4 py-3 text-sm">
      <dt className="text-muted-foreground">{label}</dt>
      <dd className="min-w-0">{children}</dd>
    </div>
  )
}

function CopyableId({ value }: { value: string }) {
  const [copied, setCopied] = useState(false)

  useEffect(() => {
    if (!copied) {
      return
    }
    const timer = setTimeout(() => setCopied(false), 1500)
    return () => clearTimeout(timer)
  }, [copied])

  const copy = () => {
    navigator.clipboard
      .writeText(value)
      .then(() => setCopied(true))
      .catch(() => setCopied(false))
  }

  return (
    <div className="flex items-start gap-1.5">
      <span className="min-w-0 break-all font-mono text-xs leading-5">{value}</span>
      <button
        type="button"
        onClick={copy}
        className="shrink-0 rounded p-1 text-muted-foreground transition-colors hover:bg-muted hover:text-foreground"
        aria-label="복사"
        title={copied ? '복사했습니다' : '복사'}
      >
        {copied ? <Check className="size-3.5 text-emerald-600" /> : <Copy className="size-3.5" />}
      </button>
    </div>
  )
}
