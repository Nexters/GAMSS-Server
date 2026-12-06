package com.nexters.gamss.wallet.service

import com.nexters.gamss.wallet.repository.TokenLedgerRepository
import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

/**
 * 유료 토큰 잔액(`token_wallet.balance`)이 원장(`token_ledger.amount`)의 합과 같은지 하루 한 번 점검한다(#247).
 *
 * 잔액은 [TokenWalletService.apply] 가 원장과 같은 트랜잭션에서 바꾸므로 정상이면 늘 같다. 어긋났다면 수동 SQL 이나
 * 버그로 한쪽만 바뀐 것이다. **자동으로 고치지 않는다.** 어느 쪽이 맞는지는 결제 기록과 스토어를 함께 봐야 알 수 있어,
 * 주체 키를 ERROR 로 남기고 [MISMATCH_METRIC] 을 올려 사람이 확인하게 한다.
 *
 * 점검이 실패해도 다음 회차가 다시 보므로 예외는 삼키고 ERROR 로 남긴다.
 */
@Component
class TokenLedgerConsistencyChecker(
    private val ledgerRepository: TokenLedgerRepository,
    meterRegistry: MeterRegistry,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    /** 기동할 때 0 으로 등록한다. 처음 어긋난 날 등록하면 `increase()` 가 그 증가를 세지 않아 경보가 빠진다. */
    private val mismatchCounter =
        Counter
            .builder(MISMATCH_METRIC)
            .description("유료 토큰 잔액이 원장 합계와 다른 주체를 점검 회차에서 본 횟수")
            .register(meterRegistry)

    @Scheduled(cron = CRON, zone = ZONE_ID)
    fun scheduledCheck() {
        runCatching { check() }
            .onFailure { log.error("유료 토큰 잔액·원장 정합성 점검 실패(무시). 다음 회차가 다시 본다", it) }
    }

    /** 어긋난 주체 수를 돌려준다. */
    fun check(): Int {
        val mismatches = ledgerRepository.findBalanceMismatches()
        if (mismatches.isEmpty()) {
            log.info("유료 토큰 잔액·원장 정합성 점검 완료: 불일치 없음")
            return 0
        }
        mismatchCounter.increment(mismatches.size.toDouble())
        // 주체가 많으면 로그가 넘치므로 앞의 일부만 남긴다. 나머지는 같은 쿼리로 다시 찾을 수 있다.
        mismatches.take(MAX_LOGGED).forEach {
            log.error(
                "유료 토큰 잔액이 원장 합계와 다릅니다. 수동 확인이 필요합니다: subjectKey={}, balance={}, ledgerTotal={}",
                it.subjectKey,
                it.balance,
                it.ledgerTotal,
            )
        }
        if (mismatches.size > MAX_LOGGED) {
            log.error("유료 토큰 잔액·원장 불일치가 {}건 더 있습니다.", mismatches.size - MAX_LOGGED)
        }
        return mismatches.size
    }

    companion object {
        const val MISMATCH_METRIC = "gamss.payment.ledger.mismatch"

        private const val ZONE_ID = "Asia/Seoul"

        /** 결제 대사 배치(04:10 Google, 04:20 Apple)가 회수를 마친 뒤, 05:00 자동 카드 배치 전에 돈다. */
        private const val CRON = "0 40 4 * * *"

        private const val MAX_LOGGED = 20
    }
}
