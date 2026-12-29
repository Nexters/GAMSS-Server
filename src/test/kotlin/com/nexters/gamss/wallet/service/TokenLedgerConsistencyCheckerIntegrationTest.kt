package com.nexters.gamss.wallet.service

import com.nexters.gamss.support.TestcontainersConfig
import com.nexters.gamss.wallet.domain.LedgerRefId
import com.nexters.gamss.wallet.domain.TokenAmount
import com.nexters.gamss.wallet.domain.TokenLedgerType
import com.nexters.gamss.wallet.domain.TokenWalletChange
import com.nexters.gamss.wallet.repository.TokenLedgerRepository
import com.nexters.gamss.wallet.repository.TokenWalletRepository
import io.micrometer.core.instrument.MeterRegistry
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@SpringBootTest
@Import(TestcontainersConfig::class)
@ExtendWith(OutputCaptureExtension::class)
class TokenLedgerConsistencyCheckerIntegrationTest {
    @Autowired
    private lateinit var checker: TokenLedgerConsistencyChecker

    @Autowired
    private lateinit var walletService: TokenWalletService

    @Autowired
    private lateinit var walletRepository: TokenWalletRepository

    @Autowired
    private lateinit var ledgerRepository: TokenLedgerRepository

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    private lateinit var meterRegistry: MeterRegistry

    @AfterEach
    fun cleanUp() {
        ledgerRepository.deleteAll()
        walletRepository.deleteAll()
    }

    @Test
    fun `지급·사용·회수를 거친 잔액은 원장 합계와 같아 불일치가 없다`() {
        walletService.apply(change(SUBJECT, TokenLedgerType.PURCHASE, 3_000, "purchase:1"))
        walletService.apply(change(SUBJECT, TokenLedgerType.CONSUME, 5_000, null))
        walletService.apply(change(SUBJECT, TokenLedgerType.PURCHASE, 1_000, "purchase:2"))
        walletService.apply(change(SUBJECT, TokenLedgerType.REFUND, 1_000, "refund:2"))
        val before = mismatches()

        assertEquals(0, checker.check())
        assertEquals(before, mismatches())
    }

    @Test
    fun `잔액만 고친 주체를 찾아 ERROR 로 남기고 카운터를 올린다`(output: CapturedOutput) {
        walletService.apply(change(SUBJECT, TokenLedgerType.PURCHASE, 3_000, "purchase:1"))
        walletService.apply(change(OTHER, TokenLedgerType.PURCHASE, 1_000, "purchase:2"))
        jdbcTemplate.update("update token_wallet set balance = balance + 500 where subject_key = ?", SUBJECT)
        val before = mismatches()

        assertEquals(1, checker.check())

        assertEquals(before + 1, mismatches())
        assertTrue(
            output.all.lines().any {
                "ERROR" in it && "subjectKey=$SUBJECT," in it && "balance=3500," in it && "ledgerTotal=3000" in it
            },
        )
    }

    @Test
    fun `지갑 행이 없는 원장은 잔액 0 으로 보고 비교한다`() {
        walletService.apply(change(SUBJECT, TokenLedgerType.PURCHASE, 3_000, "purchase:1"))
        jdbcTemplate.update("delete from token_wallet where subject_key = ?", SUBJECT)

        assertEquals(1, checker.check())
    }

    private fun mismatches(): Double = meterRegistry.get(TokenLedgerConsistencyChecker.MISMATCH_METRIC).counter().count()

    private fun change(
        subjectKey: String,
        type: TokenLedgerType,
        amount: Long,
        refId: String?,
    ) = TokenWalletChange(subjectKey, type, TokenAmount(amount), refId?.let(::LedgerRefId))

    private companion object {
        val SUBJECT = "c".repeat(64)
        val OTHER = "d".repeat(64)
    }
}
