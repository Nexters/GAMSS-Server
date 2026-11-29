import { cn } from '@/lib/utils'

export function SandboxTag({ className }: { className?: string }) {
  return (
    <span
      title="심사, TestFlight, 테스트 구매. 판매 현황에서 빠집니다."
      className={cn('rounded bg-amber-50 px-1.5 py-0.5 text-[11px] font-medium text-amber-700 ring-1 ring-inset ring-amber-600/15', className)}
    >
      Sandbox
    </span>
  )
}
