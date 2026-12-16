package com.nexters.gamss.payment.apple

import com.nexters.gamss.global.exception.BusinessException
import com.nexters.gamss.global.exception.ErrorCode

/**
 * App Store 거래 서명을 확인하지 못했다. 앱에는 스토어 장애와 같은 503([ErrorCode.PAYMENT_STORE_UNAVAILABLE])으로
 * 나간다. 앱이 거래를 끝내지(finish) 않고 다시 보내게 하려는 것이라 에러 코드는 바꾸지 않고, 지표에서 스토어 장애와
 * 가려 세려고 타입만 나눈다(#247).
 */
class AppleTransactionSignatureException : BusinessException(ErrorCode.PAYMENT_STORE_UNAVAILABLE)
