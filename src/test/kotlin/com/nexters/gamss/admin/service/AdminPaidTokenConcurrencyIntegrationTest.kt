package com.nexters.gamss.admin.service

import com.nexters.gamss.global.exception.BusinessException
import com.nexters.gamss.global.exception.ErrorCode
import com.nexters.gamss.member.domain.Member
import com.nexters.gamss.member.domain.MemberSocialIdentity
import com.nexters.gamss.member.repository.MemberRepository
import com.nexters.gamss.member.repository.MemberSocialIdentityRepository
import com.nexters.gamss.support.TestcontainersConfig
import com.nexters.gamss.wallet.domain.AdminNote
import com.nexters.gamss.wallet.repository.TokenLedgerRepository
import com.nexters.gamss.wallet.repository.TokenWalletRepository
import com.nexters.gamss.wallet.service.TokenWalletReader
import org.junit.jupiter.api.AfterEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import java.util.UUID
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** 실제 커밋끼리 경합해야 하므로 테스트 트랜잭션 롤백을 쓰지 않고 직접 정리한다. */
@SpringBootTest
@Import(TestcontainersConfig::class)
class AdminPaidTokenConcurrencyIntegrationTest {
    @Autowired
    private lateinit var adminPaidTokenService: AdminPaidTokenService

    @Autowired
    private lateinit var walletReader: TokenWalletReader

    @Autowired
    private lateinit var memberRepository: MemberRepository

    @Autowired
    private lateinit var identityRepository: MemberSocialIdentityRepository

    @Autowired
    private lateinit var walletRepository: TokenWalletRepository

    @Autowired
    private lateinit var ledgerRepository: TokenLedgerRepository

    private val createdMemberIds = mutableListOf<Long>()

    @AfterEach
    fun cleanUp() {
        ledgerRepository.deleteAll()
        walletRepository.deleteAll()
        identityRepository.deleteAll()
        memberRepository.deleteAllById(createdMemberIds)
    }

    /** 사전 조회만으로는 둘 다 "기록 없음"을 보고 통과하므로, 잠금 안에서 판정해야 한쪽이 409 로 끝난다. */
    @Test
    fun `같은 멱등 키로 금액만 다른 지급이 동시에 와도 한쪽만 반영되고 다른 쪽은 IDEMPOTENCY_KEY_REUSED 다`() {
        val member = mappedMember()
        var expectedBalance = 0L

        repeat(ROUNDS) { round ->
            val key = UUID.randomUUID()
            val outcomes = grantConcurrently(member.id, key, listOf(1_000L, 2_000L))

            val applied = outcomes.filterIsInstance<Long>()
            val rejected = outcomes.filterIsInstance<Throwable>()
            assertEquals(1, applied.size, "${round}회차: 한쪽만 반영돼야 한다 $outcomes")
            assertEquals(1, rejected.size, "${round}회차: 한쪽은 거부돼야 한다 $outcomes")
            val error = rejected.single()
            assertTrue(
                error is BusinessException && error.errorCode == ErrorCode.IDEMPOTENCY_KEY_REUSED,
                "${round}회차: IDEMPOTENCY_KEY_REUSED 가 아니다: $error",
            )
            expectedBalance += applied.single()
        }

        assertEquals(expectedBalance, walletReader.balanceOf(member.id))
        assertEquals(ROUNDS.toLong(), ledgerRepository.count())
    }

    private fun grantConcurrently(
        memberId: Long,
        key: UUID,
        amounts: List<Long>,
    ): List<Any> {
        val startLine = CyclicBarrier(amounts.size)
        val executor = Executors.newFixedThreadPool(amounts.size)
        try {
            val futures =
                amounts.map { amount ->
                    executor.submit<Any> {
                        startLine.await()
                        runCatching { adminPaidTokenService.grant(memberId, amount, key, NOTE).appliedAmount }
                            .getOrElse { it }
                    }
                }
            return futures.map { it.get(30, TimeUnit.SECONDS) }
        } finally {
            executor.shutdownNow()
            executor.awaitTermination(5, TimeUnit.SECONDS)
        }
    }

    private fun mappedMember(): Member {
        val member = memberRepository.save(Member("concurrent@a.com"))
        createdMemberIds += member.id
        identityRepository.save(MemberSocialIdentity(member.id, "%064d".format(member.id)))
        return member
    }

    private companion object {
        const val ROUNDS = 30
        val NOTE = AdminNote("admin@gamss.kr", "장애 보상")
    }
}
