package com.nexters.gamss.wallet.service

import com.nexters.gamss.wallet.domain.LedgerRefId

/**
 * 같은 멱등 키로 다른 변경이 들어왔다. 잠금 안에서 판정하므로 동시 요청도 여기서 걸린다.
 *
 * 구매 경로에서는 그대로 서버 오류여야 하므로 [IllegalStateException] 을 잇고, 화면 실수일 수 있는 쪽만 골라 번역한다.
 */
class TokenLedgerReplayMismatchException(
    refId: LedgerRefId?,
) : IllegalStateException("같은 멱등 키로 다른 변경이 들어왔습니다: refId=$refId")
