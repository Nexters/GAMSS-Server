package com.nexters.gamss.wallet.repository

import com.nexters.gamss.wallet.domain.TokenLedgerEntry
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface TokenLedgerRepository : JpaRepository<TokenLedgerEntry, Long> {
    fun findByRefId(refId: String): TokenLedgerEntry?

    fun existsByRefId(refId: String): Boolean

    fun findBySubjectKey(
        subjectKey: String,
        pageable: Pageable,
    ): Page<TokenLedgerEntry>

    /**
     * 잔액과 원장 합계가 다른 주체. 지갑이 없는 원장(지갑 행만 지워진 경우)은 잔액을 0 으로 보고 비교한다.
     *
     * 지갑 쪽과 원장 쪽을 **한 문장**으로 읽는다. 한 문장은 InnoDB 의 스냅샷 하나로 읽으므로, 점검하는 동안 커밋된 지급이
     * 잔액에만 보이고 원장에는 안 보이는 일이 없다. 두 번에 나눠 읽으면 그 사이 커밋된 변동이 한쪽에만 잡혀 정상인 주체를
     * 불일치로 보고한다(트랜잭션 없이 부르면 문장마다 새 스냅샷이다).
     */
    @Query(
        value =
            "select w.subject_key as subjectKey, w.balance as balance, coalesce(l.total, 0) as ledgerTotal " +
                "from token_wallet w " +
                "left join (select subject_key, cast(sum(amount) as signed) as total from token_ledger group by subject_key) l " +
                "on l.subject_key = w.subject_key " +
                "where w.balance <> coalesce(l.total, 0) " +
                "union all " +
                "select l.subject_key as subjectKey, 0 as balance, cast(sum(l.amount) as signed) as ledgerTotal " +
                "from token_ledger l " +
                "where not exists (select 1 from token_wallet w where w.subject_key = l.subject_key) " +
                "group by l.subject_key " +
                "having sum(l.amount) <> 0",
        nativeQuery = true,
    )
    fun findBalanceMismatches(): List<LedgerMismatchProjection>
}
